package com.mahdiwafy.keyvault.provider.bitwarden.usecase.internal

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.io.ioEffect
import com.mahdiwafy.keyvault.common.model.AccountId
import com.mahdiwafy.keyvault.common.model.DAccount
import com.mahdiwafy.keyvault.common.model.GoogleDriveLocation
import com.mahdiwafy.keyvault.common.model.Premium
import com.mahdiwafy.keyvault.common.model.S3Location
import com.mahdiwafy.keyvault.common.model.WebDavLocation
import com.mahdiwafy.keyvault.common.service.file.FileServiceImpl
import com.mahdiwafy.keyvault.common.service.googledrive.GoogleDriveClientFactory
import com.mahdiwafy.keyvault.common.service.googledrive.InMemoryGoogleDriveClient
import com.mahdiwafy.keyvault.common.service.keepass.FakeKeePassWebDavClientFactory
import com.mahdiwafy.keyvault.common.service.logging.LogRepositoryBridge
import com.mahdiwafy.keyvault.common.service.s3.InMemoryS3ClientFactory
import com.mahdiwafy.keyvault.common.service.s3.S3ClientFactory
import com.mahdiwafy.keyvault.common.service.webdav.WebDavClientFactory
import com.mahdiwafy.keyvault.common.usecase.GetAccounts
import com.mahdiwafy.keyvault.common.usecase.GetPurchased
import com.mahdiwafy.keyvault.common.usecase.QueueSyncById
import com.mahdiwafy.keyvault.common.usecase.SyncById
import com.mahdiwafy.keyvault.common.usecase.WatchdogImpl
import com.mahdiwafy.keyvault.common.usecase.WindowCoroutineScope
import com.mahdiwafy.keyvault.crypto.staging.DefaultStagingSpoolFactory
import com.mahdiwafy.keyvault.data.Database
import com.mahdiwafy.keyvault.feature.home.settings.accounts.model.AccountType
import com.mahdiwafy.keyvault.provider.bitwarden.sync.v2.keepass.TestVaultDatabaseManager
import com.mahdiwafy.keyvault.provider.bitwarden.sync.v2.keepass.testBase64Service
import com.mahdiwafy.keyvault.provider.bitwarden.sync.v2.keepass.testCryptoGenerator
import com.mahdiwafy.keyvault.common.service.crypto.CryptoGenerator
import kotlin.uuid.Uuid
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.flowOf

/** An [AddKeePassAccountImpl] and the syncs that it started. */
internal data class AddKeePassAccountFixture(
    val useCase: AddKeePassAccountImpl,
    val queuedSyncs: List<AccountId>,
    val directSyncs: List<AccountId>,
)

internal fun createAddKeePassAccountFixture(
    db: Database,
    scope: CoroutineScope,
    purchased: Boolean = true,
    accounts: List<DAccount> = emptyList(),
    syncFailure: Throwable? = null,
    watchdog: WatchdogImpl = WatchdogImpl(LogRepositoryBridge(emptyList())),
    webDavClientFactory: WebDavClientFactory = FakeKeePassWebDavClientFactory(),
    s3ClientFactory: S3ClientFactory = InMemoryS3ClientFactory(),
    googleDriveClientFactory: GoogleDriveClientFactory = GoogleDriveClientFactory { InMemoryGoogleDriveClient() },
): AddKeePassAccountFixture {
    val queuedSyncs = mutableListOf<AccountId>()
    val directSyncs = mutableListOf<AccountId>()
    val queueSyncById = object : QueueSyncById {
        override fun invoke(accountId: AccountId): IO<Unit> = ioEffect {
            queuedSyncs += accountId
        }
    }
    val syncById = object : SyncById {
        override fun invoke(accountId: AccountId): IO<Boolean> = ioEffect {
            directSyncs += accountId
            syncFailure?.let { throw it }
            true
        }
    }
    val getPurchased = object : GetPurchased {
        override fun invoke() = flowOf(if (purchased) Premium.PURCHASED else Premium.NONE)
    }
    val getAccounts = object : GetAccounts {
        override fun invoke() = flowOf(accounts)
    }
    val useCase = AddKeePassAccountImpl(
        getPurchased = getPurchased,
        getAccounts = getAccounts,
        queueSyncById = queueSyncById,
        syncById = syncById,
        supervisor = watchdog,
        windowCoroutineScope = TestWindowCoroutineScope(scope),
        logRepository = LogRepositoryBridge(emptyList()),
        // A constant ID would let the collision guard mask duplicate database checks.
        cryptoGenerator = object : CryptoGenerator by testCryptoGenerator {
            override fun uuid(): String = Uuid.random().toString()
        },
        fileService = FileServiceImpl(),
        base64Service = testBase64Service,
        webDavClientFactory = webDavClientFactory,
        s3ClientFactory = s3ClientFactory,
        googleDriveClientFactory = googleDriveClientFactory,
        stagingSpoolFactory = DefaultStagingSpoolFactory(),
        db = TestVaultDatabaseManager(db),
    )
    return AddKeePassAccountFixture(
        useCase = useCase,
        queuedSyncs = queuedSyncs,
        directSyncs = directSyncs,
    )
}

private class TestWindowCoroutineScope(
    scope: CoroutineScope,
) : WindowCoroutineScope, CoroutineScope by scope

internal fun addKeePassAccountParams(
    mode: AddKeePassAccountParams.Mode,
    dbUri: String,
    password: String,
    dbFileName: String = "vault.kdbx",
    managedByApp: Boolean = false,
    keyUri: String? = null,
    webDav: WebDavLocation.File? = null,
    s3: S3Location.Object? = null,
    googleDrive: GoogleDriveLocation.File? = null,
    syncMode: AddKeePassAccountParams.SyncMode = AddKeePassAccountParams.SyncMode.Queued,
) = AddKeePassAccountParams(
    mode = mode,
    dbUri = dbUri,
    dbFileName = dbFileName,
    managedByApp = managedByApp,
    webDav = webDav,
    s3 = s3,
    googleDrive = googleDrive,
    keyUri = keyUri,
    password = password,
    syncMode = syncMode,
)

/** An account that [GetAccounts] reports, for the premium check. */
internal fun keePassAccount(
    id: String,
) = DAccount(
    id = AccountId(id),
    username = null,
    host = "local",
    webVaultUrl = null,
    localVaultUrl = null,
    type = AccountType.KEEPASS,
)
