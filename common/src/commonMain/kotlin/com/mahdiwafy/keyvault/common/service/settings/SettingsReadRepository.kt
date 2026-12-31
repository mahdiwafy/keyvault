package com.mahdiwafy.keyvault.common.service.settings

import com.mahdiwafy.keyvault.common.model.GlobalShortcutsConfig
import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.model.AllowScreenshots
import com.mahdiwafy.keyvault.common.model.AppColors
import com.mahdiwafy.keyvault.common.model.AppFont
import com.mahdiwafy.keyvault.common.model.AppReleaseCache
import com.mahdiwafy.keyvault.common.model.AppTheme
import com.mahdiwafy.keyvault.common.model.AppUpdateLevel
import com.mahdiwafy.keyvault.common.model.AppVersionLog
import com.mahdiwafy.keyvault.common.model.AttachmentsOfflineNetwork
import com.mahdiwafy.keyvault.common.model.AutoUnlockSettings
import com.mahdiwafy.keyvault.common.model.AutotypeSpeed
import com.mahdiwafy.keyvault.common.model.GpgAgentFilter
import com.mahdiwafy.keyvault.common.model.GpgKeyserverConfig
import com.mahdiwafy.keyvault.common.model.NavAnimation
import com.mahdiwafy.keyvault.common.model.NavItemsConfig
import com.mahdiwafy.keyvault.common.model.PasskeyRelayServer
import com.mahdiwafy.keyvault.common.model.SshAgentFilter
import com.mahdiwafy.keyvault.common.service.agent.AgentApprovalCacheConfigProvider
import com.mahdiwafy.keyvault.common.service.agent.AgentApprovalCachePolicy
import com.mahdiwafy.keyvault.common.service.keyvalue.KeyValuePreference
import com.mahdiwafy.keyvault.common.service.keyvalue.backup.KeyValueBackupState
import com.mahdiwafy.keyvault.common.service.licensekey.model.LicenseEntitlement
import kotlinx.coroutines.flow.Flow
import kotlin.time.Duration
import kotlin.time.Instant

/**
 * @author Wafy
 */
interface SettingsReadRepository {
    /**
     * Returns all the key-value keys used in the
     * repository.
     */
    fun getPrefs(
        includeInternalPrefs: Boolean = false,
    ): List<KeyValuePreference<*>>

    fun backup(): IO<KeyValueBackupState>

    //
    // Actual settings
    //

    fun getGlobalShortcuts(): Flow<GlobalShortcutsConfig>

    fun getAutofillDefaultMatchDetection(): Flow<String>

    fun getAutofillLockedSuggestions(): Flow<Boolean>

    fun getAutofillInlineSuggestions(): Flow<Boolean>

    fun getAutofillKeyboardMoveToNextField(): Flow<Boolean>

    fun getAutofillKeyboardSwitchBack(): Flow<Boolean>

    fun getAutofillManualSelection(): Flow<Boolean>

    fun getAutofillRespectAutofillOff(): Flow<Boolean>

    fun getAutofillSaveRequest(): Flow<Boolean>

    fun getAutofillSaveUri(): Flow<Boolean>

    fun getPasskeyRelayServer(): Flow<PasskeyRelayServer?>

    fun getAdvertisePasskeysSupport(): Flow<Boolean>

    fun getAdvertisePasswordsSupport(): Flow<Boolean>

    fun getAutofillCopyTotp(): Flow<Boolean>

    fun getVaultPersist(): Flow<Boolean>

    fun getVaultLockAfterReboot(): Flow<Boolean>

    fun getVaultTimeout(): Flow<Duration?>

    fun getVaultScreenLock(): Flow<Boolean>

    fun getBiometricTimeout(): Flow<Duration?>

    fun getAutoUnlockSettings(): Flow<AutoUnlockSettings>

    fun getBiometricRequireConfirmation(): Flow<Boolean>

    fun getClipboardClearDelay(): Flow<Duration?>

    fun getClipboardUpdateDuration(): Flow<Duration?>

    fun getConcealFields(): Flow<Boolean>

    fun getAllowScreenshots(): Flow<AllowScreenshots>

    fun getOnboardingLastVisitInstant(): Flow<Instant?>

    fun getCheckPwnedPasswords(): Flow<Boolean>

    fun getCheckPwnedServices(): Flow<Boolean>

    fun getCheckTwoFA(): Flow<Boolean>

    fun getCheckPinPasswords(): Flow<Boolean>

    fun getCheckPasskeys(): Flow<Boolean>

    fun getWriteAccess(): Flow<Boolean>

    fun getDebugPremium(): Flow<Boolean>

    fun getDebugScreenDelay(): Flow<Boolean>

    fun getCachePremium(): Flow<Boolean>

    fun getCacheLicenseExpiry(): Flow<LicenseEntitlement.Expiry?>

    fun getCacheNavItemsConfig(): Flow<NavItemsConfig?>

    fun getAppIcons(): Flow<Boolean>

    fun getWebsiteIcons(): Flow<Boolean>

    fun getMarkdown(): Flow<Boolean>

    fun getAutotypeSpeed(): Flow<AutotypeSpeed>

    fun getWebDavTransactions(): Flow<Boolean>

    fun getAttachmentsOfflineAll(): Flow<Boolean>

    fun getAttachmentsOfflineMaxSize(): Flow<Long>

    fun getAttachmentsOfflineNetwork(): Flow<AttachmentsOfflineNetwork>

    fun getSshAgent(): Flow<Boolean>

    fun getSshAgentApprovalWindow(): Flow<Duration>

    /** How long an SSH agent approval prompt waits for the user; infinite never expires. */
    fun getSshAgentApprovalTimeout(): Flow<Duration>

    fun getSshAgentApprovalCachePolicy(): Flow<AgentApprovalCachePolicy>

    fun getSshAgentApprovalCacheConfig(): AgentApprovalCacheConfigProvider<AgentApprovalCachePolicy>

    fun getSshAgentDisplayKeyNames(): Flow<Boolean>

    fun getSshAgentBookmarksConfig(): Flow<Boolean>

    fun getSshAgentFilter(): Flow<SshAgentFilter>

    fun getGpgAgent(): Flow<Boolean>

    fun getBrowserExtensionEnabled(): Flow<Boolean>

    /** Whether extensions may reach the app over WebSocket too. */
    fun getBrowserExtensionWebSocket(): Flow<Boolean>

    /** The CLI IDs of the browsers whose connectors the user removed. */
    fun getBrowserExtensionRemovedConnectors(): Flow<Set<String>>

    fun getGpgAgentApprovalWindow(): Flow<Duration>

    /** How long a GPG agent approval prompt waits for the user; infinite never expires. */
    fun getGpgAgentApprovalTimeout(): Flow<Duration>

    fun getGpgAgentApprovalCachePolicy(): Flow<AgentApprovalCachePolicy>

    fun getGpgAgentApprovalCacheConfig(): AgentApprovalCacheConfigProvider<AgentApprovalCachePolicy>

    /** How long an MCP client, or a reader of a local `.env` file, keeps an approval. */
    fun getEnvironmentsMcpApprovalWindow(): Flow<Duration>

    /** How long an MCP or local `.env` file approval prompt waits for the user; infinite never expires. */
    fun getEnvironmentsMcpApprovalTimeout(): Flow<Duration>

    fun getEnvironmentsMcpApprovalCacheConfig(): AgentApprovalCacheConfigProvider<AgentApprovalCachePolicy>

    /** How long a terminal tab keeps a `keyvault` CLI approval. */
    fun getCliApprovalWindow(): Flow<Duration>

    /** How long a `keyvault` CLI approval prompt waits for the user; infinite never expires. */
    fun getCliApprovalTimeout(): Flow<Duration>

    fun getCliApprovalCacheConfig(): AgentApprovalCacheConfigProvider<AgentApprovalCachePolicy>

    /** How long a paired browser keeps an approval to fill an item on a site. */
    fun getBrowserExtensionApprovalWindow(): Flow<Duration>

    /** How long a browser extension approval prompt waits for the user; infinite never expires. */
    fun getBrowserExtensionApprovalTimeout(): Flow<Duration>

    fun getBrowserExtensionApprovalCacheConfig(): AgentApprovalCacheConfigProvider<AgentApprovalCachePolicy>

    fun getGpgAgentDisplayKeyNames(): Flow<Boolean>

    fun getGpgAgentFilter(): Flow<GpgAgentFilter>

    fun getGpgKeyserverConfig(): Flow<GpgKeyserverConfig>

    fun getGpgKeyserverAutoRefresh(): Flow<Boolean>

    fun getGpgKeyserverRefreshInterval(): Flow<Duration>

    fun getGpgKeyserverLastRefresh(): Flow<Instant?>

    fun getAgentHistoryRetention(): Flow<Duration>

    fun getGeneratorHistoryRetention(): Flow<Duration>

    fun getAppUpdateLevel(): Flow<AppUpdateLevel>

    fun getAppUpdateDelay(): Flow<Duration>

    fun getAppUpdateCache(): Flow<AppReleaseCache?>

    fun getAppUpdateNotifiedTag(): Flow<String?>

    fun getAppVersionLog(): Flow<List<AppVersionLog>>

    fun getNavAnimation(): Flow<NavAnimation?>

    fun getNavLabel(): Flow<Boolean>

    fun getNavItemsConfig(): Flow<NavItemsConfig?>

    fun getFont(): Flow<AppFont?>

    fun getTheme(): Flow<AppTheme?>

    fun getThemeUseAmoledDark(): Flow<Boolean>

    fun getThemeM3Expressive(): Flow<Boolean>

    fun getKeepScreenOn(): Flow<Boolean>

    fun getGravatar(): Flow<Boolean>

    fun getAllowTwoPanelLayoutInPortrait(): Flow<Boolean>

    fun getAllowTwoPanelLayoutInLandscape(): Flow<Boolean>

    fun getUseExternalBrowser(): Flow<Boolean>

    fun getStartInBackground(): Flow<Boolean>

    fun getCloseToTray(): Flow<Boolean>

    fun getMinimizeOnCopy(): Flow<Boolean>

    fun getUiScale(): Flow<Float>

    fun getColors(): Flow<AppColors?>

    fun getLocale(): Flow<String?>

    fun getExposedDatabaseKey(): Flow<ByteArray?>

    fun getExposedContentPublicKey(): Flow<ByteArray?>
}
