package com.mahdiwafy.keyvault.di

import com.mahdiwafy.keyvault.common.service.appsync.AppSyncRecorder
import com.mahdiwafy.keyvault.common.service.exposedaccount.ExposedAccountSyncer
import com.mahdiwafy.keyvault.common.service.exposedaccount.impl.ExposedAccountSyncerImpl
import com.mahdiwafy.keyvault.common.service.gpgagent.GpgPublicKeySyncer
import com.mahdiwafy.keyvault.common.service.gpgagent.impl.GpgPublicKeySyncerImpl
import com.mahdiwafy.keyvault.common.service.sshagent.SshAgentPublicKeySyncer
import com.mahdiwafy.keyvault.common.service.sshagent.bookmarks.SshBookmarksSource
import com.mahdiwafy.keyvault.common.service.sshagent.bookmarks.impl.SshBookmarksSourceImpl
import com.mahdiwafy.keyvault.common.service.sshagent.impl.SshAgentPublicKeySyncerImpl
import com.mahdiwafy.keyvault.common.service.urlblock.UrlBlockExposedSyncer
import com.mahdiwafy.keyvault.common.service.urlblock.impl.UrlBlockExposedSyncerImpl
import com.mahdiwafy.keyvault.common.usecase.GetSshAgentCiphers
import com.mahdiwafy.keyvault.common.usecase.SupervisorRead
import com.mahdiwafy.keyvault.common.usecase.SyncAll
import com.mahdiwafy.keyvault.common.usecase.SyncById
import com.mahdiwafy.keyvault.common.usecase.Watchdog
import com.mahdiwafy.keyvault.common.usecase.WatchdogImpl
import com.mahdiwafy.keyvault.common.usecase.impl.GetSshAgentCiphersImpl
import com.mahdiwafy.keyvault.core.store.DatabaseSyncer
import com.mahdiwafy.keyvault.feature.nativeaccount.codec.NativeAccountCrypto
import com.mahdiwafy.keyvault.feature.p2psync.crypto.P2pCrypto
import com.mahdiwafy.keyvault.provider.bitwarden.sync.v2.bitwarden.SyncByBitwardenTokenV2Impl
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.SyncAllImpl
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.SyncByIdImpl
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.internal.SyncByBitwardenToken
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.internal.SyncByKeePassToken
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.internal.SyncByKeePassTokenImpl
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.internal.SyncByNativeAccountToken
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.internal.SyncByToken
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.internal.SyncByTokenImpl
import com.mahdiwafy.keyvault.provider.keyvault.KeyVaultAuthorityKeys
import com.mahdiwafy.keyvault.provider.keyvault.KeyVaultRosterAlertsImpl
import com.mahdiwafy.keyvault.provider.keyvault.P2pGroupHosts
import com.mahdiwafy.keyvault.provider.keyvault.QueueP2pSync
import com.mahdiwafy.keyvault.provider.keyvault.applink.AppLinkComponents
import com.mahdiwafy.keyvault.provider.keyvault.applink.AppLinkDeviceSettings
import com.mahdiwafy.keyvault.provider.keyvault.applink.AppLinkLauncher
import com.mahdiwafy.keyvault.provider.keyvault.applink.AppLinkService
import com.mahdiwafy.keyvault.provider.keyvault.applink.AppLinkSync
import com.mahdiwafy.keyvault.provider.keyvault.applink.AppLinkWorker
import com.mahdiwafy.keyvault.provider.keyvault.applink.AppSyncSwitches
import com.mahdiwafy.keyvault.provider.keyvault.crypto.NativeP2pCrypto
import com.mahdiwafy.keyvault.provider.keyvault.enroll.KeyVaultEnrollmentCoordinator
import com.mahdiwafy.keyvault.provider.keyvault.session.KeyVaultSessionLauncher
import com.mahdiwafy.keyvault.provider.keyvault.session.KeyVaultSessionRegistry
import com.mahdiwafy.keyvault.provider.keyvault.sync.KeyVaultSyncExchange
import com.mahdiwafy.keyvault.provider.nativeaccount.NativeAccountCleanup
import com.mahdiwafy.keyvault.provider.nativeaccount.NativeAccountFactory
import com.mahdiwafy.keyvault.provider.nativeaccount.blob.NativeAttachmentDownloadSettings
import com.mahdiwafy.keyvault.provider.nativeaccount.blob.NativeBlobStore
import com.mahdiwafy.keyvault.provider.nativeaccount.crypto.NativeAccountCryptoImpl
import com.mahdiwafy.keyvault.provider.nativeaccount.host.NativeHostStatements
import com.mahdiwafy.keyvault.provider.nativeaccount.keep.NativeKeptCopyDiscard
import com.mahdiwafy.keyvault.provider.nativeaccount.keys.NativeApprovalStore
import com.mahdiwafy.keyvault.provider.nativeaccount.keys.NativeApprovalStoreManager
import com.mahdiwafy.keyvault.provider.nativeaccount.keys.NativeHardwareKey
import com.mahdiwafy.keyvault.provider.nativeaccount.keys.NativeKeyWrapping
import com.mahdiwafy.keyvault.provider.nativeaccount.keys.NativeWaitingKit
import com.mahdiwafy.keyvault.provider.nativeaccount.keys.NoNativeHardwareKey
import com.mahdiwafy.keyvault.provider.nativeaccount.keys.nativeApprovalStore
import com.mahdiwafy.keyvault.provider.nativeaccount.link.NativeLinkNetwork
import com.mahdiwafy.keyvault.provider.nativeaccount.link.NativeLinkWorker
import com.mahdiwafy.keyvault.provider.nativeaccount.link.NativeLinks
import com.mahdiwafy.keyvault.provider.nativeaccount.link.NativeRelayStorage
import com.mahdiwafy.keyvault.provider.nativeaccount.pairing.NativeAccountPairingLauncher
import com.mahdiwafy.keyvault.provider.nativeaccount.pairing.NativeAccountPairings
import com.mahdiwafy.keyvault.provider.nativeaccount.people.NativeAccountPeople
import com.mahdiwafy.keyvault.provider.nativeaccount.people.NativeDevicePresence
import com.mahdiwafy.keyvault.provider.nativeaccount.people.NativeStorageUsage
import com.mahdiwafy.keyvault.provider.nativeaccount.people.NativeVaultFingerprints
import com.mahdiwafy.keyvault.provider.nativeaccount.save.NativeAccountSave
import com.mahdiwafy.keyvault.provider.nativeaccount.store.NativeStatementSnapshots
import com.mahdiwafy.keyvault.provider.nativeaccount.sync.NativeBlobOnDemand
import com.mahdiwafy.keyvault.provider.nativeaccount.sync.NativeDeviceEnrolment
import com.mahdiwafy.keyvault.provider.nativeaccount.sync.NativeSessions
import com.mahdiwafy.keyvault.provider.nativeaccount.sync.NativeSyncFailures
import com.mahdiwafy.keyvault.provider.nativeaccount.sync.NativeSyncStatus
import com.mahdiwafy.keyvault.provider.nativeaccount.usecase.SyncByNativeAccountTokenImpl
import kotlinx.coroutines.job
import org.koin.dsl.bind
import org.koin.dsl.binds
import org.koin.dsl.module
import org.koin.plugin.module.dsl.scoped
import kotlin.time.Clock

internal class VaultSyncModule {
    val module = module {
        scope<VaultSessionScope> {
            scoped<ExposedAccountSyncerImpl> {
                ExposedAccountSyncerImpl(
                    getProfiles = get(),
                    exposedAccountRepository = get(),
                    logRepository = get(),
                )
            } bind ExposedAccountSyncer::class

            scoped<GetSshAgentCiphersImpl> {
                GetSshAgentCiphersImpl(
                    filterContext = get(),
                    getCiphers = get(),
                    getSshAgentFilter = get(),
                    windowCoroutineScope = get(),
                )
            } bind GetSshAgentCiphers::class

            scoped<SshAgentPublicKeySyncerImpl> {
                SshAgentPublicKeySyncerImpl(
                    getSshAgentCiphers = get(),
                    getSshAgent = get(),
                    getSshAgentDisplayKeyNames = get(),
                    sshAgentPublicKeyRepository = get(),
                    cryptoGenerator = get(),
                    base64Service = get(),
                    logRepository = get(),
                )
            } bind SshAgentPublicKeySyncer::class

            scoped<UrlBlockExposedSyncerImpl> {
                UrlBlockExposedSyncerImpl(
                    urlBlockRepository = get(),
                    urlBlockRepositoryExposed = get(),
                    logRepository = get(),
                )
            } bind UrlBlockExposedSyncer::class

            scoped<SshBookmarksSourceImpl> {
                SshBookmarksSourceImpl(
                    getCiphers = get(),
                    getSshAgentCiphers = get(),
                    sshCertificateParser = get(),
                    cryptoGenerator = get(),
                    base64Service = get(),
                )
            } bind SshBookmarksSource::class

            scoped<GpgPublicKeySyncer> {
                GpgPublicKeySyncerImpl(
                    filterContext = get(),
                    getCiphers = get(),
                    getGpgAgent = get(),
                    getGpgAgentFilter = get(),
                    getGpgAgentDisplayKeyNames = get(),
                    gpgPublicKeyRepository = get(),
                    logRepository = get(),
                    gpgKeyMetadataResolver = get(),
                )
            }

            scoped<SyncAllImpl>() bind SyncAll::class

            scoped<SyncByIdImpl>() bind SyncById::class

            scoped<SyncByTokenImpl> {
                SyncByTokenImpl(
                    syncByBitwardenToken = get(),
                    syncByKeePassToken = get(),
                    syncByNativeAccountToken = get(),
                    pendingUploadGarbageCollector = get(),
                    offlineAttachmentReconciler = get(),
                )
            } bind SyncByToken::class

            scoped<SyncByBitwardenToken> {
                SyncByBitwardenTokenV2Impl(
                    logRepository = get(),
                    cipherEncryptor = get(),
                    cryptoGenerator = get(),
                    base64Service = get(),
                    getPasswordStrength = get(),
                    gpgKeyMetadataResolver = getOrNull(),
                    json = get(),
                    httpClientProvider = get(),
                    db = get(),
                    dbSyncer = get(),
                    pendingUploadCoordinator = get(),
                    watchdog = get(),
                    markBackupAsDirty = get(),
                    gpgCertificateMaterialReconciler = get(),
                )
            }

            scoped<SyncByKeePassToken> {
                SyncByKeePassTokenImpl(
                    logRepository = get(),
                    cryptoGenerator = get(),
                    base32Service = get(),
                    base64Service = get(),
                    fileService = get(),
                    getPasswordStrength = get(),
                    gpgCertificateMaterialReconciler = get(),
                    gpgKeyMetadataResolver = getOrNull(),
                    json = get(),
                    db = get(),
                    pendingUploadCoordinator = get(),
                    stagingSpoolFactory = get(),
                    webDavClientFactory = get(),
                    s3ClientFactory = get(),
                    googleDriveClientFactory = get(),
                    watchdog = get(),
                )
            }

            // Native accounts: the cryptography over the native library,
            // the keys at rest, and the sync of one account.
            scoped<NativeAccountCryptoImpl>() bind NativeAccountCrypto::class
            // No platform's hardware key is wired yet: Android's and
            // Apple's key stores come later.
            scoped<NoNativeHardwareKey>() bind NativeHardwareKey::class
            scoped<NativeKeyWrapping>()
            scoped<NativeAccountFactory>()
            // The blob files of native accounts: one store for the vault, which
            // knows what its running operations own.
            scoped<NativeBlobStore> {
                NativeBlobStore(
                    db = get(),
                    dirProvider = get(),
                    crypto = get(),
                    clock = Clock.System,
                )
            }
            scoped<NativeAttachmentDownloadSettings>()
            scoped<NativeApprovalStore> { nativeApprovalStore(get()) }
            scoped<NativeAccountCleanup> { NativeAccountCleanup(get(), get(), get(), get(), get()) }
            scoped<NativeApprovalStoreManager> {
                NativeApprovalStoreManager(get(), get(), get(), get(), get(), get()).also { manager ->
                    requireNotNull(getSource<VaultScopeSource>()).onSessionClose(manager::close)
                }
            }
            scoped<SyncByNativeAccountToken> {
                SyncByNativeAccountTokenImpl(
                    db = get(),
                    crypto = get(),
                    clock = Clock.System,
                    blobs = get(),
                    links = get<NativeLinks>(),
                    watchdog = get(),
                    status = get(),
                    failures = get(),
                    logRepository = get(),
                    session = requireNotNull(getSource<VaultScopeSource>()).coroutineScope.coroutineContext,
                    snapshots = get(),
                )
            }
            // The statements of each native account as a transaction committed
            // them, shared by the stores that read it at the same state; an
            // entry nobody takes goes after a while, and every one with the vault.
            scoped<NativeStatementSnapshots> {
                NativeStatementSnapshots().also { snapshots ->
                    val source = requireNotNull(getSource<VaultScopeSource>())
                    snapshots.expireIn(source.coroutineScope)
                    source.onSessionClose(snapshots::close)
                }
            }
            // The save, the one way in for what a user changes, and
            // what a host signs with the app password.
            // The sessions of every native account: what a save, a host's
            // statement and an arrival tell, and what a removal closes.
            scoped<NativeSessions> {
                NativeSessions(
                    db = get(),
                    crypto = get(),
                    clock = Clock.System,
                    blobs = get(),
                    snapshots = get(),
                )
            }
            // An attachment whose file is on another device: fetched when it is
            // opened, from the sessions the account's link brings up.
            scoped<NativeBlobOnDemand> {
                NativeBlobOnDemand(
                    sessions = get(),
                    links = get<NativeLinks>(),
                )
            }
            scoped<NativeAccountSave> {
                NativeAccountSave(
                    db = get(),
                    crypto = get(),
                    clock = Clock.System,
                    changed = get<NativeSessions>(),
                    snapshots = get(),
                )
            }
            scoped<NativeHostStatements> {
                NativeHostStatements(
                    approvals = get(),
                    db = get(),
                    crypto = get(),
                    wrapping = get(),
                    clock = Clock.System,
                    blobs = get(),
                    sessions = get(),
                )
            }
            // Discarding a kept copy of a native account.
            scoped<NativeKeptCopyDiscard> {
                NativeKeptCopyDiscard(
                    db = get(),
                    crypto = get(),
                    clock = Clock.System,
                    blobs = get(),
                    snapshots = get(),
                )
            }
            // The code of a native account's recovery kit while it waits to be saved.
            scoped<NativeWaitingKit> {
                NativeWaitingKit(
                    db = get(),
                    crypto = get(),
                    wrapping = get(),
                    clock = Clock.System,
                )
            }
            // Whether this device's relay keeps a native account's changes for offline devices.
            scoped<NativeRelayStorage> {
                NativeRelayStorage(
                    db = get(),
                )
            }
            // The people of a native account, for a screen.
            scoped<NativeAccountPeople> {
                NativeAccountPeople(
                    db = get(),
                    crypto = get(),
                    snapshots = get(),
                )
            }
            // The fingerprint of a native account's vault, for a screen.
            scoped<NativeVaultFingerprints> {
                NativeVaultFingerprints(
                    db = get(),
                    crypto = get(),
                )
            }
            // What a native account takes on this device, for a screen.
            scoped<NativeStorageUsage> {
                NativeStorageUsage(
                    db = get(),
                )
            }
            // Whether this device reaches the devices of a native account, for a screen.
            scoped<NativeDevicePresence> {
                NativeDevicePresence(
                    db = get(),
                    sessions = get(),
                )
            }
            // How the sync of a native account is doing, for a screen.
            scoped<NativeSyncStatus> {
                NativeSyncStatus(
                    db = get(),
                    links = get(),
                    presence = get(),
                    supervisor = get(),
                    clock = Clock.System,
                    failures = get(),
                )
            }
            // Why the native accounts do not sync, for the accounts' metas and a screen.
            scoped<NativeSyncFailures>()
            scoped<NativeDeviceEnrolment> {
                NativeDeviceEnrolment(
                    crypto = get(),
                    wrapping = get(),
                )
            }
            // The links of the native accounts: a relay connection of each
            // account's own, closed with the vault; held in the foreground,
            // and leased by a sync of one account.
            scoped<NativeLinks> {
                NativeLinks(
                    db = get(),
                    crypto = get(),
                    sessions = get(),
                    network = NativeLinkNetwork.unshared(json = get()),
                    transportFactory = get(),
                    cryptoGenerator = get(),
                    cipherEncryptor = get(),
                    connectivityService = get(),
                    clock = Clock.System,
                    relayBudgets = get(),
                    failures = get(),
                ).also { links ->
                    requireNotNull(getSource<VaultScopeSource>()).onSessionClose(links::close)
                }
            }
            scoped<NativeLinkWorker> {
                NativeLinkWorker(
                    db = get(),
                    cleanup = get(),
                    links = get(),
                )
            }
            // Adding a native account to another device: each pairing on a
            // connection of its own.
            scoped<NativeAccountPairings> {
                NativeAccountPairings(
                    db = get(),
                    crypto = get(),
                    enrolment = get(),
                    wrapping = get(),
                    changed = get<NativeSessions>(),
                    network = NativeLinkNetwork.unshared(json = get()),
                    unlocked = requireNotNull(getSource<VaultScopeSource>()).coroutineScope.coroutineContext.job,
                    transportFactory = get(),
                    cryptoGenerator = get(),
                    cipherEncryptor = get(),
                    clock = Clock.System,
                    cleanup = get(),
                    sessions = get(),
                    getPurchased = get(),
                    getAccounts = get(),
                    getAppLinkThisDevice = get(),
                    temporaryDir = get(),
                )
            } bind NativeAccountPairingLauncher::class

            scoped<NativeP2pCrypto>() bind P2pCrypto::class

            scoped<KeyVaultAuthorityKeys> {
                KeyVaultAuthorityKeys(
                    cryptoGenerator = get(),
                    cipherEncryptor = get(),
                )
            }

            // Linked apps, wired once.
            scoped<AppLinkComponents> {
                AppLinkComponents(
                    db = get(),
                    crypto = get(),
                    cryptoGenerator = get(),
                    authorityKeys = get(),
                    settings = get(),
                    getPurchased = get(),
                    roomConnector = get(),
                    compressor = get(),
                    connectivityService = get(),
                    logRepository = get(),
                    rosterAlerts = KeyVaultRosterAlertsImpl(
                        crypto = get(),
                        context = get(),
                        showNotification = get(),
                    ),
                    relayMailboxes = get(),
                ).also { components ->
                    requireNotNull(getSource<VaultScopeSource>()).onSessionClose(components::close)
                }
            }

            scoped<AppSyncSwitches> {
                get<AppLinkComponents>().switches
            }

            scoped<AppLinkDeviceSettings> {
                get<AppLinkComponents>().deviceSettings
            }

            scoped<AppSyncRecorder> {
                get<AppLinkComponents>().recorder
            }

            scoped<AppLinkService> {
                get<AppLinkComponents>().service
            }

            scoped<P2pGroupHosts> {
                get<AppLinkComponents>().hosts
            } bind QueueP2pSync::class

            scoped<AppLinkSync> {
                get<AppLinkComponents>().sync
            } bind AppLinkLauncher::class

            // The one owner of the connections of the sync groups.
            scoped<KeyVaultSessionRegistry> {
                get<AppLinkComponents>().registry
            } binds arrayOf(
                KeyVaultSessionLauncher::class,
                KeyVaultSyncExchange::class,
            )

            scoped<KeyVaultEnrollmentCoordinator> {
                get<AppLinkComponents>().enrollment
            }

            scoped<AppLinkWorker>()

            scoped<WatchdogImpl>()

            scoped<Watchdog> {
                get<WatchdogImpl>()
            }

            scoped<SupervisorRead> {
                get<WatchdogImpl>()
            }

            scoped<DatabaseSyncer> {
                DatabaseSyncer(
                    cryptoGenerator = get(),
                )
            }
        }
    }
}
