package com.mahdiwafy.keyvault.common.service.database.vault

import app.cash.sqldelight.ColumnAdapter
import app.cash.sqldelight.db.AfterVersion
import app.cash.sqldelight.db.QueryResult
import app.cash.sqldelight.db.SqlDriver
import com.mahdiwafy.keyvault.common.io.bind
import com.mahdiwafy.keyvault.common.io.effectMap
import com.mahdiwafy.keyvault.common.io.io
import com.mahdiwafy.keyvault.common.io.map
import com.mahdiwafy.keyvault.common.io.retry
import com.mahdiwafy.keyvault.common.io.shared
import com.mahdiwafy.keyvault.common.model.GpgUsageHistoryRequestType
import com.mahdiwafy.keyvault.common.model.GpgUsageHistoryResponseType
import com.mahdiwafy.keyvault.common.model.GpgKeyserverVerificationStatus
import com.mahdiwafy.keyvault.common.model.MasterKey
import com.mahdiwafy.keyvault.common.model.CliAgentUsageHistoryClient
import com.mahdiwafy.keyvault.common.model.CliAgentUsageHistoryRequestType
import com.mahdiwafy.keyvault.common.model.CliAgentUsageHistoryResponseType
import com.mahdiwafy.keyvault.common.model.SshUsageHistoryRequestType
import com.mahdiwafy.keyvault.common.model.SshUsageHistoryResponseType
import com.mahdiwafy.keyvault.common.service.attachment.offline.AttachmentOfflineKeptBy
import com.mahdiwafy.keyvault.common.service.database.DatabaseSqlManager
import com.mahdiwafy.keyvault.common.service.database.EnumCodeToLongAdapter
import com.mahdiwafy.keyvault.common.service.database.EnumCodeToStringAdapter
import com.mahdiwafy.keyvault.common.service.database.InstantToLongAdapter
import com.mahdiwafy.keyvault.common.service.database.ObjectToStringAdapter
import com.mahdiwafy.keyvault.common.service.logging.LogRepository
import com.mahdiwafy.keyvault.core.store.bitwarden.BitwardenCipher
import com.mahdiwafy.keyvault.core.store.bitwarden.BitwardenCollection
import com.mahdiwafy.keyvault.core.store.bitwarden.BitwardenEquivalentDomain
import com.mahdiwafy.keyvault.core.store.bitwarden.BitwardenFolder
import com.mahdiwafy.keyvault.core.store.bitwarden.BitwardenMeta
import com.mahdiwafy.keyvault.core.store.bitwarden.BitwardenOrganization
import com.mahdiwafy.keyvault.core.store.bitwarden.BitwardenProfile
import com.mahdiwafy.keyvault.core.store.bitwarden.BitwardenSend
import com.mahdiwafy.keyvault.core.store.bitwarden.ServiceToken
import com.mahdiwafy.keyvault.data.AttachmentOffline
import com.mahdiwafy.keyvault.data.BarcodeUsageHistory
import com.mahdiwafy.keyvault.data.CipherFilter
import com.mahdiwafy.keyvault.data.CipherUsageHistory
import com.mahdiwafy.keyvault.data.Database
import com.mahdiwafy.keyvault.data.GpgKeyserverState
import com.mahdiwafy.keyvault.data.GpgUsageHistory
import com.mahdiwafy.keyvault.data.GeneratorWordlist
import com.mahdiwafy.keyvault.data.GeneratorEmailRelay
import com.mahdiwafy.keyvault.data.GeneratorHistory
import com.mahdiwafy.keyvault.data.PrivilegedApp
import com.mahdiwafy.keyvault.data.CliAgentUsageHistory
import com.mahdiwafy.keyvault.data.SshUsageHistory
import com.mahdiwafy.keyvault.data.UrlBlock
import com.mahdiwafy.keyvault.data.UrlOverride
import com.mahdiwafy.keyvault.data.WatchtowerThreat
import com.mahdiwafy.keyvault.data.bitwarden.Account
import com.mahdiwafy.keyvault.data.bitwarden.Cipher
import com.mahdiwafy.keyvault.data.bitwarden.Collection
import com.mahdiwafy.keyvault.data.bitwarden.EquivalentDomains
import com.mahdiwafy.keyvault.data.bitwarden.Folder
import com.mahdiwafy.keyvault.data.bitwarden.Meta
import com.mahdiwafy.keyvault.data.bitwarden.Organization
import com.mahdiwafy.keyvault.data.bitwarden.Profile
import com.mahdiwafy.keyvault.data.bitwarden.Send
import com.mahdiwafy.keyvault.data.pwnage.AccountBreach
import com.mahdiwafy.keyvault.data.pwnage.PasswordBreach
import com.mahdiwafy.keyvault.provider.bitwarden.entity.HibpBreachGroup
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlin.time.Instant
import kotlinx.serialization.InternalSerializationApi
import kotlinx.serialization.KSerializer
import kotlinx.serialization.json.Json
import kotlinx.serialization.serializer

class VaultDatabaseManagerImpl(
    private val logRepository: LogRepository,
    private val json: Json,
    private val sqlManager: DatabaseSqlManager<Database>,
    masterKey: MasterKey,
    private val mutationDispatcher: CoroutineDispatcher = Dispatchers.IO,
) : VaultDatabaseManager {
    companion object {
        private const val TAG = "DatabaseManager"

        private val mutex = Mutex()
    }

    private val bitwardenCipherToStringAdapter = BitwardenCipherToStringAdapter(json)
    private val bitwardenSendToStringAdapter = BitwardenSendToStringAdapter(json)
    private val bitwardenCollectionToStringAdapter = BitwardenCollectionToStringAdapter(json)
    private val bitwardenEquivalentDomainsToStringAdapter = BitwardenEquivalentDomainsToStringAdapter(json)
    private val bitwardenFolderToStringAdapter = BitwardenFolderToStringAdapter(json)
    private val bitwardenMetaToStringAdapter = BitwardenMetaToStringAdapter(json)
    private val bitwardenOrganizationToStringAdapter = BitwardenOrganizationToStringAdapter(json)
    private val bitwardenProfileToStringAdapter = BitwardenProfileToStringAdapter(json)
    private val bitwardenTokenToStringAdapter = BitwardenTokenToStringAdapter(json)
    private val hibpAccountBreachToStringAdapter = HibpAccountBreachToStringAdapter(json)

    private val dbIo = io(masterKey)
        .effectMap(Dispatchers.IO) { masterKey ->
            val databaseFactory = { driver: SqlDriver ->
                Database(
                    driver = driver,
                    barcodeUsageHistoryAdapter = BarcodeUsageHistory.Adapter(InstantToLongAdapter),
                    cipherUsageHistoryAdapter = CipherUsageHistory.Adapter(InstantToLongAdapter),
                    sshUsageHistoryAdapter = SshUsageHistory.Adapter(
                        requestAdapter = EnumCodeToLongAdapter(SshUsageHistoryRequestType::of) { it.code },
                        responseAdapter = EnumCodeToLongAdapter(SshUsageHistoryResponseType::of) { it.code },
                        createdAtAdapter = InstantToLongAdapter,
                    ),
                    gpgUsageHistoryAdapter = GpgUsageHistory.Adapter(
                        requestAdapter = EnumCodeToLongAdapter(GpgUsageHistoryRequestType::of) { it.code },
                        responseAdapter = EnumCodeToLongAdapter(GpgUsageHistoryResponseType::of) { it.code },
                        createdAtAdapter = InstantToLongAdapter,
                    ),
                    cliAgentUsageHistoryAdapter = CliAgentUsageHistory.Adapter(
                        clientAdapter = EnumCodeToLongAdapter(CliAgentUsageHistoryClient::of) { it.code },
                        requestAdapter = EnumCodeToLongAdapter(CliAgentUsageHistoryRequestType::of) { it.code },
                        responseAdapter = EnumCodeToLongAdapter(CliAgentUsageHistoryResponseType::of) { it.code },
                        createdAtAdapter = InstantToLongAdapter,
                    ),
                    gpgKeyserverStateAdapter = GpgKeyserverState.Adapter(
                        verificationStatusAdapter = EnumCodeToLongAdapter(
                            decoder = GpgKeyserverVerificationStatus::of,
                            encoder = { it.code },
                        ),
                        publicationStatusAdapter = EnumCodeToLongAdapter(
                            decoder = GpgKeyserverVerificationStatus::of,
                            encoder = { it.code },
                        ),
                        lastCheckedAtAdapter = InstantToLongAdapter,
                        lastRefreshedAtAdapter = InstantToLongAdapter,
                    ),
                    cipherFilterAdapter = CipherFilter.Adapter(
                        updatedAtAdapter = InstantToLongAdapter,
                        createdAtAdapter = InstantToLongAdapter,
                    ),
                    generatorHistoryAdapter = GeneratorHistory.Adapter(InstantToLongAdapter),
                    generatorWordlistAdapter = GeneratorWordlist.Adapter(InstantToLongAdapter),
                    generatorEmailRelayAdapter = GeneratorEmailRelay.Adapter(InstantToLongAdapter),
                    urlBlockAdapter = UrlBlock.Adapter(InstantToLongAdapter),
                    urlOverrideAdapter = UrlOverride.Adapter(InstantToLongAdapter),
                    cipherAdapter = Cipher.Adapter(
                        updatedAtAdapter = InstantToLongAdapter,
                        data_Adapter = bitwardenCipherToStringAdapter,
                    ),
                    sendAdapter = Send.Adapter(bitwardenSendToStringAdapter),
                    collectionAdapter = Collection.Adapter(bitwardenCollectionToStringAdapter),
                    equivalentDomainsAdapter = EquivalentDomains.Adapter(bitwardenEquivalentDomainsToStringAdapter),
                    folderAdapter = Folder.Adapter(bitwardenFolderToStringAdapter),
                    metaAdapter = Meta.Adapter(bitwardenMetaToStringAdapter),
                    organizationAdapter = Organization.Adapter(bitwardenOrganizationToStringAdapter),
                    profileAdapter = Profile.Adapter(bitwardenProfileToStringAdapter),
                    accountAdapter = Account.Adapter(bitwardenTokenToStringAdapter),
                    passwordBreachAdapter = PasswordBreach.Adapter(
                        updatedAtAdapter = InstantToLongAdapter,
                    ),
                    accountBreachAdapter = AccountBreach.Adapter(
                        updatedAtAdapter = InstantToLongAdapter,
                        data_Adapter = hibpAccountBreachToStringAdapter,
                    ),
                    watchtowerThreatAdapter = WatchtowerThreat.Adapter(
                        reportedAtAdapter = InstantToLongAdapter,
                    ),
                    privilegedAppAdapter = PrivilegedApp.Adapter(
                        createdAtAdapter = InstantToLongAdapter,
                    ),
                    attachmentOfflineAdapter = AttachmentOffline.Adapter(
                        keptByAdapter = EnumCodeToStringAdapter(AttachmentOfflineKeptBy::of) { it.code },
                        createdAtAdapter = InstantToLongAdapter,
                        cachedAtAdapter = InstantToLongAdapter,
                    ),
                )
            }
            val callbacks = arrayOf(
                AfterVersion(
                    afterVersion = 11,
                ) { driver ->
                    val ciphers = driver.executeQuery(
                        identifier = null,
                        sql = "SELECT data FROM cipher",
                        mapper = { cursor ->
                            val ciphers = sequence<BitwardenCipher> {
                                while (cursor.next().value) {
                                    val cipher = kotlin.run {
                                        val data = cursor.getString(0)!!
                                        bitwardenCipherToStringAdapter.decode(data)
                                    }
                                    yield(cipher)
                                }
                            }.toList()
                            QueryResult.Value(ciphers)
                        },
                        parameters = 0,
                    ).value
                    ciphers.forEach { cipher ->
                        val sql = "UPDATE cipher SET updatedAt = ? WHERE cipherId = ?"
                        driver.execute(
                            identifier = null,
                            sql = sql,
                            parameters = 2,
                            binders = {
                                val revisionDate = InstantToLongAdapter.encode(cipher.revisionDate)
                                bindLong(0, revisionDate)
                                bindString(1, cipher.cipherId)
                            },
                        )
                    }
                },
            )
            val sqlHelper = sqlManager
                .create(masterKey, databaseFactory, Database.Schema, *callbacks)
                .bind()
            sqlHelper
        }
        .retry { e, attempt ->
            e.printStackTrace()
            false
        }
        .shared("dbIo")

    override fun get() = dbIo.map { it.database }

    override fun <T> mutate(
        tag: String,
        block: suspend (Database) -> T,
    ) = dbIo
        .effectMap(mutationDispatcher) { db ->
            logRepository.add(tag = TAG, message = "Adding '$tag' database lock.")
            mutex.withLock {
                try {
                    block(db.database)
                } finally {
                    withContext(NonCancellable) {
                        logRepository.add(tag = TAG, message = "Removing '$tag' database lock.")
                    }
                }
            }
        }

    /**
     * Changes the password of the database. After executing the function, you must create a
     * new database manager with a new master key.
     */
    override fun changePassword(newMasterKey: MasterKey) = dbIo
        .effectMap(mutationDispatcher) { db ->
            mutex.withLock {
                // A model upgrade may have released the lock to read the old vault.
                db.database.nativeUpgradeGuardQueries.invalidateAll()
                db.changePassword(newMasterKey).bind()
            }
        }
}

private class BitwardenCipherToStringAdapter(
    private val json: Json,
) : ColumnAdapter<BitwardenCipher, String> by ObjectToStringAdapter(json)

private class BitwardenSendToStringAdapter(
    private val json: Json,
) : ColumnAdapter<BitwardenSend, String> by ObjectToStringAdapter(json)

private class BitwardenCollectionToStringAdapter(
    private val json: Json,
) : ColumnAdapter<BitwardenCollection, String> by ObjectToStringAdapter(json)

private class BitwardenEquivalentDomainsToStringAdapter(
    private val json: Json,
) : ColumnAdapter<BitwardenEquivalentDomain, String> by ObjectToStringAdapter(json)

private class BitwardenFolderToStringAdapter(
    private val json: Json,
) : ColumnAdapter<BitwardenFolder, String> by ObjectToStringAdapter(json)

internal class BitwardenMetaToStringAdapter(
    private val json: Json,
) : ColumnAdapter<BitwardenMeta, String> by ObjectToStringAdapter(json)

private class BitwardenOrganizationToStringAdapter(
    private val json: Json,
) : ColumnAdapter<BitwardenOrganization, String> by ObjectToStringAdapter(json)

private class BitwardenProfileToStringAdapter(
    private val json: Json,
) : ColumnAdapter<BitwardenProfile, String> by ObjectToStringAdapter(json)

private class BitwardenTokenToStringAdapter(
    private val json: Json,
) : ColumnAdapter<ServiceToken, String> by ObjectToStringAdapter(json)

private class HibpAccountBreachToStringAdapter(
    private val json: Json,
) : ColumnAdapter<HibpBreachGroup, String> by ObjectToStringAdapter(json)
