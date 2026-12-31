package com.mahdiwafy.keyvault.integration.p2p

import com.mahdiwafy.keyvault.common.io.bind
import com.mahdiwafy.keyvault.common.model.DAccount
import com.mahdiwafy.keyvault.common.model.DAppLinkThisDevice
import com.mahdiwafy.keyvault.common.service.file.FileServiceImpl
import com.mahdiwafy.keyvault.common.service.serialization.createApplicationJson
import com.mahdiwafy.keyvault.common.service.text.impl.Base64ServiceImpl
import com.mahdiwafy.keyvault.common.usecase.GetAccounts
import com.mahdiwafy.keyvault.common.usecase.GetAppLinkThisDevice
import com.mahdiwafy.keyvault.core.store.bitwarden.BitwardenCipher
import com.mahdiwafy.keyvault.core.store.bitwarden.BitwardenService
import com.mahdiwafy.keyvault.core.store.bitwarden.NativeAccountToken
import com.mahdiwafy.keyvault.crypto.NativeCipherEncryptor
import com.mahdiwafy.keyvault.crypto.NativeCryptoGenerator
import com.mahdiwafy.keyvault.feature.auth.keyvault.pairing.KeyVaultPairing
import com.mahdiwafy.keyvault.feature.nativeaccount.body.ItemIds
import com.mahdiwafy.keyvault.feature.nativeaccount.model.Id
import com.mahdiwafy.keyvault.feature.nativeaccount.pair.PairingPurpose
import com.mahdiwafy.keyvault.provider.bitwarden.upload.PendingUploadDirProvider
import com.mahdiwafy.keyvault.provider.bitwarden.upload.PendingUploadDirectory
import com.mahdiwafy.keyvault.provider.bitwarden.upload.PendingUploadScope
import com.mahdiwafy.keyvault.provider.keyvault.enroll.EnrollmentStep
import com.mahdiwafy.keyvault.provider.keyvault.transport.KeyVaultTransportFactory
import com.mahdiwafy.keyvault.provider.keyvault.transport.RelayQueueBudgets
import com.mahdiwafy.keyvault.provider.nativeaccount.NativeAccountCleanup
import com.mahdiwafy.keyvault.provider.nativeaccount.NativeAccountFactory
import com.mahdiwafy.keyvault.provider.nativeaccount.blob.NativeBlobStore
import com.mahdiwafy.keyvault.provider.nativeaccount.crypto.NativeAccountCryptoImpl
import com.mahdiwafy.keyvault.provider.nativeaccount.keys.NativeKeyWrapping
import com.mahdiwafy.keyvault.provider.nativeaccount.keys.NoNativeHardwareKey
import com.mahdiwafy.keyvault.provider.nativeaccount.link.NativeLinkNetwork
import com.mahdiwafy.keyvault.provider.nativeaccount.link.NativeLinks
import com.mahdiwafy.keyvault.provider.nativeaccount.pairing.NativeAccountPairings
import com.mahdiwafy.keyvault.provider.nativeaccount.save.NativeAccountSave
import com.mahdiwafy.keyvault.provider.nativeaccount.save.NativeChange
import com.mahdiwafy.keyvault.provider.nativeaccount.save.NativeSave
import com.mahdiwafy.keyvault.provider.nativeaccount.save.NativeSaveAnswer
import com.mahdiwafy.keyvault.provider.nativeaccount.sync.NativeDeviceEnrolment
import com.mahdiwafy.keyvault.provider.nativeaccount.sync.NativeSessions
import com.mahdiwafy.keyvault.util.io.atomic.AtomicPathComponent
import com.mahdiwafy.keyvault.util.io.atomic.AtomicRelativePath
import com.mahdiwafy.keyvault.util.io.toLocalPath
import kotlinx.coroutines.Job
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue
import kotlin.time.Clock

/** One native account on the same encrypted on-disk database as the other P2P scenarios. */
internal class NativeE2eDevice(
    private val app: P2pE2eDevice,
    transports: KeyVaultTransportFactory,
) : AutoCloseable {
    private val db = app.db
    private val crypto = NativeAccountCryptoImpl()
    private val generator = NativeCryptoGenerator()
    private val cipher = NativeCipherEncryptor(generator, Base64ServiceImpl())
    private val hardware = NoNativeHardwareKey()
    private val wrapping = NativeKeyWrapping(hardware)
    private val network = NativeLinkNetwork.unshared(createApplicationJson())

    /** Ends as the device closes, as the vault's lock does: it cuts the connections of the pairings. */
    private val unlocked = Job()
    private val blobs = NativeBlobStore(
        db = db,
        dirProvider = object : PendingUploadDirProvider {
            override suspend fun get(scope: PendingUploadScope) = PendingUploadDirectory(
                root = app.directory.toPath().toLocalPath(),
                relativePath = AtomicRelativePath.fromComponents(
                    AtomicPathComponent.parse(scope.namespace),
                    AtomicPathComponent.parse(scope.accountId),
                ),
            )
        },
        crypto = crypto,
    )
    private val sessions = NativeSessions(db, crypto, Clock.System, blobs = blobs)
    val links = NativeLinks(
        db = db,
        crypto = crypto,
        sessions = sessions,
        network = network,
        transportFactory = transports,
        cryptoGenerator = generator,
        cipherEncryptor = cipher,
        connectivityService = OnlineConnectivityService,
        clock = Clock.System,
        relayBudgets = RelayQueueBudgets(),
    )
    private val pairings = NativeAccountPairings(
        db = db,
        crypto = crypto,
        enrolment = NativeDeviceEnrolment(crypto, wrapping),
        wrapping = wrapping,
        changed = sessions,
        network = network,
        unlocked = unlocked,
        transportFactory = transports,
        cryptoGenerator = generator,
        cipherEncryptor = cipher,
        clock = Clock.System,
        cleanup = NativeAccountCleanup(db, FileServiceImpl(), hardware, blobs),
        sessions = sessions,
        getPurchased = PurchasedPremium,
        getAccounts = object : GetAccounts {
            override fun invoke() = flowOf(emptyList<DAccount>())
        },
        getAppLinkThisDevice = object : GetAppLinkThisDevice {
            override fun invoke() = flowOf(DAppLinkThisDevice(app.name, app.network))
        },
    )

    private lateinit var token: NativeAccountToken
    val id get() = token.id

    suspend fun pair(other: NativeE2eDevice) = coroutineScope {
        val factory = NativeAccountFactory(crypto, wrapping)
        factory.draft("Owner").use { draft ->
            token = factory.token(draft, MASTER_PASSWORD).copy(
                relayUrl = app.network.relayUrl,
                relayStorage = app.network.relayStorage,
            )
            db.mutate(TAG) { database ->
                database.transaction { factory.install(database, token, draft, Clock.System.now()) }
            }.bind()
        }
        val shower = pairings.show(id, other.app.name, { MASTER_PASSWORD }, this)
        val reader = other.pairings.read(PairingPurpose.AddDevice, app.name, { MASTER_PASSWORD }, this)
        shower.showCode()
        reader.scanCode()
        reader.await<EnrollmentStep.Scanning>()
        reader.submitCode(shower.await<EnrollmentStep.ShowCode>().code)
        assertTrue(shower.await<EnrollmentStep.Verify>().sas == reader.await<EnrollmentStep.Verify>().sas)
        shower.approve()
        reader.approve()
        shower.await<EnrollmentStep.Done>()
        reader.await<EnrollmentStep.Done>()
        other.token = other.db.mutate(TAG) { database ->
            database.accountQueries.get().executeAsList().mapNotNull { it.data_ as? NativeAccountToken }.single()
        }.bind()
        assertEquals(token.relayUrl, other.token.relayUrl)
        assertEquals(token.relayStorage, other.token.relayStorage)
        assertTrue(token.account == other.token.account && token.device != other.token.device)
    }

    private suspend inline fun <reified T : EnrollmentStep> KeyVaultPairing.await(): T {
        val next = step.first { it is T || it is EnrollmentStep.Failed }
        return assertIs<T>(next, app.name)
    }

    suspend fun add(
        name: String,
        notes: String = "small",
    ): String {
        val row = BitwardenCipher(
            accountId = id,
            cipherId = ItemIds.text(Id.of(crypto.randomBytes(16))),
            revisionDate = Clock.System.now(),
            service = BitwardenService(),
            name = name,
            notes = notes,
            favorite = false,
            reprompt = BitwardenCipher.RepromptType.None,
            type = BitwardenCipher.Type.SecureNote,
            secureNote = BitwardenCipher.SecureNote(),
        )
        val save = NativeAccountSave(db, crypto, Clock.System, sessions)
        assertIs<NativeSaveAnswer.Saved>(save(id, NativeSave(listOf(NativeChange.NewItem(row)))).bind())
        return row.cipherId
    }

    suspend fun read(cipherId: String): BitwardenCipher? = db.mutate(TAG) { database ->
        database.cipherQueries.getByCipherId(cipherId).executeAsOneOrNull()?.takeIf { it.accountId == id }?.data_
    }.bind()

    fun settledWith(other: NativeE2eDevice): Boolean =
        sessions.isSettled(id, Id.parseHex(checkNotNull(other.token.device)))

    override fun close() {
        links.close()
        unlocked.cancel()
    }

    private companion object {
        const val TAG = "NativeE2e"
    }
}
