package com.mahdiwafy.keyvault.common.service.session

import com.mahdiwafy.keyvault.common.service.browser.BrowserEmailAliases
import com.mahdiwafy.keyvault.common.service.browser.BrowserLoginMatcher
import com.mahdiwafy.keyvault.common.service.download.BitwardenAttachmentSourceLoader
import com.mahdiwafy.keyvault.common.NotificationsWorker
import com.mahdiwafy.keyvault.common.model.CipherFilterContext
import com.mahdiwafy.keyvault.common.model.MasterSession
import com.mahdiwafy.keyvault.common.service.attachment.offline.OfflineAttachmentReader
import com.mahdiwafy.keyvault.common.service.attachment.offline.OfflineAttachmentReconciler
import com.mahdiwafy.keyvault.common.service.backup.BackupConfigRepository
import com.mahdiwafy.keyvault.common.service.backup.BackupRunner
import com.mahdiwafy.keyvault.common.service.crypto.GpgKeyMetadataResolver
import com.mahdiwafy.keyvault.common.service.download.KeePassAttachmentSourceLoader
import com.mahdiwafy.keyvault.common.service.editor.EditorDraftStore
import com.mahdiwafy.keyvault.common.service.download.NativeAttachmentSourceLoader
import com.mahdiwafy.keyvault.common.service.exposedaccount.ExposedAccountSyncer
import com.mahdiwafy.keyvault.common.service.gpgagent.GpgPublicKeySyncer
import com.mahdiwafy.keyvault.common.service.history.HistoryRetentionWorker
import com.mahdiwafy.keyvault.common.service.gpgkeyserver.GpgKeyserverRefreshWorker
import com.mahdiwafy.keyvault.common.service.icon.AccountIconServers
import com.mahdiwafy.keyvault.common.service.keyvalue.VaultSettingsKeyValueStore
import com.mahdiwafy.keyvault.common.service.licensekey.impl.LicenseSyncer
import com.mahdiwafy.keyvault.common.service.pendinghistory.PendingUsageHistoryFlushRunner
import com.mahdiwafy.keyvault.common.service.sshagent.SshAgentPublicKeySyncer
import com.mahdiwafy.keyvault.common.service.sshagent.bookmarks.SshBookmarksSource
import com.mahdiwafy.keyvault.common.service.urlblock.UrlBlockExposedSyncer
import com.mahdiwafy.keyvault.common.usecase.AddCipherUsedAutofillHistory
import com.mahdiwafy.keyvault.common.usecase.GetCanWrite
import com.mahdiwafy.keyvault.common.usecase.GetCollections
import com.mahdiwafy.keyvault.common.usecase.GetFolders
import com.mahdiwafy.keyvault.common.usecase.GetNetworkProxy
import com.mahdiwafy.keyvault.common.usecase.AddCredentialCipher
import com.mahdiwafy.keyvault.common.usecase.AddCipherUsedPasskeyHistory
import com.mahdiwafy.keyvault.common.usecase.AddCliAgentUsageHistory
import com.mahdiwafy.keyvault.common.usecase.AddGpgUsageHistory
import com.mahdiwafy.keyvault.common.usecase.AddSshUsageHistory
import com.mahdiwafy.keyvault.common.usecase.AddUriCipher
import com.mahdiwafy.keyvault.common.usecase.AddUrlBlock
import com.mahdiwafy.keyvault.common.usecase.GetAccounts
import com.mahdiwafy.keyvault.common.usecase.GetAutofillCopyTotp
import com.mahdiwafy.keyvault.common.usecase.GetCiphers
import com.mahdiwafy.keyvault.common.usecase.GetLicensePremium
import com.mahdiwafy.keyvault.common.usecase.GetProfiles
import com.mahdiwafy.keyvault.common.usecase.GetTotpCode
import com.mahdiwafy.keyvault.provider.keyvault.applink.AppLinkWorker
import com.mahdiwafy.keyvault.provider.nativeaccount.link.NativeLinkWorker
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job

/** Returns dependencies only while the supplied vault session is active. */
fun interface AppWorkerSessionAccess {
    operator fun invoke(session: MasterSession.Key): AppWorkerSessionDependencies?
}

class AppWorkerSessionDependencies(
    val notificationsWorker: NotificationsWorker,
    val exposedAccountSyncer: ExposedAccountSyncer,
    val sshAgentPublicKeySyncer: SshAgentPublicKeySyncer,
    val urlBlockExposedSyncer: UrlBlockExposedSyncer,
    val gpgPublicKeySyncer: GpgPublicKeySyncer,
    val gpgKeyserverRefreshWorker: GpgKeyserverRefreshWorker,
    val historyRetentionWorker: HistoryRetentionWorker,
    val editorDraftStore: EditorDraftStore,
    val licenseSyncer: LicenseSyncer,
    val appLinkWorker: AppLinkWorker,
    val offlineAttachmentReconciler: OfflineAttachmentReconciler,
    val nativeLinkWorker: NativeLinkWorker,
)

fun interface PendingUsageHistorySessionAccess {
    operator fun invoke(session: MasterSession.Key): PendingUsageHistoryFlushRunner?
}

fun interface AccountSessionAccess {
    operator fun invoke(session: MasterSession.Key): GetAccounts?
}

fun interface AccountIconServerSessionAccess {
    operator fun invoke(session: MasterSession.Key): AccountIconServers?
}

fun interface WatchtowerSessionAccess {
    operator fun invoke(session: MasterSession.Key): WatchtowerSessionWorkers?
}

class WatchtowerSessionWorkers(
    private val launchClient: (CoroutineScope) -> Job,
    private val launchNotifications: (CoroutineScope) -> Job,
) {
    fun launch(scope: CoroutineScope) {
        launchClient(scope)
        launchNotifications(scope)
    }
}

fun interface VaultLicenseSessionAccess {
    operator fun invoke(session: MasterSession.Key): GetLicensePremium?
}

fun interface NetworkProxySessionAccess {
    operator fun invoke(session: MasterSession.Key): GetNetworkProxy?
}

internal fun interface AttachmentSessionAccess {
    operator fun invoke(session: MasterSession.Key): KeePassAttachmentSourceLoader?
}

fun interface OfflineAttachmentSessionAccess {
    operator fun invoke(session: MasterSession.Key): OfflineAttachmentReader?
}

internal fun interface NativeAttachmentSessionAccess {
    operator fun invoke(session: MasterSession.Key): NativeAttachmentSourceLoader?
}

fun interface BackupConfigSessionAccess {
    operator fun invoke(session: MasterSession.Key): BackupConfigRepository?
}

fun interface BackupRunnerSessionAccess {
    operator fun invoke(session: MasterSession.Key): BackupRunner?
}

fun interface SshAgentSessionAccess {
    operator fun invoke(session: MasterSession.Key): SshAgentSessionDependencies?
}

class SshAgentSessionDependencies(
    val getCiphers: GetCiphers,
    val addSshUsageHistory: AddSshUsageHistory?,
    val filterContext: CipherFilterContext,
)

fun interface SshBookmarksSessionAccess {
    operator fun invoke(session: MasterSession.Key): SshBookmarksSource?
}

fun interface GpgAgentSessionAccess {
    operator fun invoke(session: MasterSession.Key): GpgAgentSessionDependencies?
}

class GpgAgentSessionDependencies(
    val getCiphers: GetCiphers,
    val addGpgUsageHistory: AddGpgUsageHistory?,
    val metadataResolver: GpgKeyMetadataResolver?,
    val filterContext: CipherFilterContext,
)

internal fun interface BitwardenAttachmentSessionAccess {
    operator fun invoke(session: com.mahdiwafy.keyvault.common.model.MasterSession.Key):
        BitwardenAttachmentSourceLoader?
}

fun interface CliAgentSessionAccess {
    operator fun invoke(session: MasterSession.Key): AddCliAgentUsageHistory?
}

/**
 * The vault of the browser extension integration: what its operations read
 * and write while the vault session is active.
 */
fun interface BrowserExtensionSessionAccess {
    operator fun invoke(session: MasterSession.Key): BrowserExtensionSessionDependencies?
}

/** What the operations of the browser extensions read and write in the vault. */
@Suppress("LongParameterList") // One dependency per concern of the operations.
class BrowserExtensionSessionDependencies(
    val emailAliases: BrowserEmailAliases,
    val getCiphers: GetCiphers,
    val getProfiles: GetProfiles,
    val loginMatcher: BrowserLoginMatcher,
    /** Whether a login fill also releases the item's current one-time password. */
    val getAutofillCopyTotp: GetAutofillCopyTotp,
    val getTotpCode: GetTotpCode,
    val addCipherUsedAutofillHistory: AddCipherUsedAutofillHistory,
    /** Adds the page to an item the user found by search, if they ask. */
    val addUriCipher: AddUriCipher,
    /** Adds the blocked URI of "Never save on this site". */
    val addUrlBlock: AddUrlBlock,
    // Passkeys.
    val getCanWrite: GetCanWrite,
    val getCollections: GetCollections,
    /** Names the folder of each item that `suggest` lists. */
    val getFolders: GetFolders,
    val addCredentialCipher: AddCredentialCipher,
    val addCipherUsedPasskeyHistory: AddCipherUsedPasskeyHistory,
    /** Holds the vault's record of the pairings, which confirms the one outside of it. */
    val vaultSettings: VaultSettingsKeyValueStore,
)
