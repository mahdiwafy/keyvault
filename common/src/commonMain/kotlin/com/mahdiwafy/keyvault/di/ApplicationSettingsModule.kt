package com.mahdiwafy.keyvault.di

import com.mahdiwafy.keyvault.common.service.Files
import com.mahdiwafy.keyvault.common.service.exposedaccount.ExposedAccountRepository
import com.mahdiwafy.keyvault.common.service.exposedaccount.impl.ExposedAccountRepositoryImpl
import com.mahdiwafy.keyvault.common.service.id.IdRepository
import com.mahdiwafy.keyvault.common.service.id.impl.IdRepositoryImpl
import com.mahdiwafy.keyvault.common.service.justgetmydata.JustGetMyDataService
import com.mahdiwafy.keyvault.common.service.justgetmydata.impl.JustGetMyDataServiceImpl
import com.mahdiwafy.keyvault.common.service.keyvalue.KeyValueStoreFactory
import com.mahdiwafy.keyvault.common.service.logging.LogRepository
import com.mahdiwafy.keyvault.common.service.logging.LogRepositoryBridge
import com.mahdiwafy.keyvault.common.service.logging.LogSinkRegistry
import com.mahdiwafy.keyvault.common.service.logging.PlatformLogSinkRegistry
import com.mahdiwafy.keyvault.common.service.logging.inmemory.InMemoryLogRepository
import com.mahdiwafy.keyvault.common.service.logging.inmemory.InMemoryLogRepositoryImpl
import com.mahdiwafy.keyvault.common.service.settings.SettingsReadRepository
import com.mahdiwafy.keyvault.common.service.settings.SettingsReadWriteRepository
import com.mahdiwafy.keyvault.common.service.settings.impl.SettingsRepositoryImpl
import com.mahdiwafy.keyvault.common.service.state.StateRepository
import com.mahdiwafy.keyvault.common.service.state.impl.StateRepositoryImpl
import com.mahdiwafy.keyvault.common.service.urlblock.impl.UrlBlockRepositoryExposed
import com.mahdiwafy.keyvault.common.service.vault.KeyReadRepository
import com.mahdiwafy.keyvault.common.service.vault.KeyReadWriteRepository
import com.mahdiwafy.keyvault.common.service.vault.impl.KeyRepositoryImpl
import com.mahdiwafy.keyvault.common.usecase.GetAllowScreenshots
import com.mahdiwafy.keyvault.common.usecase.GetAllowScreenshotsVariants
import com.mahdiwafy.keyvault.common.usecase.GetAllowTwoPanelLayoutInLandscape
import com.mahdiwafy.keyvault.common.usecase.GetAllowTwoPanelLayoutInPortrait
import com.mahdiwafy.keyvault.common.usecase.GetAppBuildType
import com.mahdiwafy.keyvault.common.usecase.GetAppIcons
import com.mahdiwafy.keyvault.common.usecase.GetAppVersion
import com.mahdiwafy.keyvault.common.usecase.GetAppVersionCode
import com.mahdiwafy.keyvault.common.usecase.GetAppVersionName
import com.mahdiwafy.keyvault.common.usecase.GetAttachmentsOfflineAll
import com.mahdiwafy.keyvault.common.usecase.GetAttachmentsOfflineMaxSize
import com.mahdiwafy.keyvault.common.usecase.GetAttachmentsOfflineMaxSizeVariants
import com.mahdiwafy.keyvault.common.usecase.GetAttachmentsOfflineNetwork
import com.mahdiwafy.keyvault.common.usecase.GetAttachmentsOfflinePolicy
import com.mahdiwafy.keyvault.common.usecase.GetAutofillBlockedUrisExposed
import com.mahdiwafy.keyvault.common.usecase.GetBrowserExtensionApprovalTimeout
import com.mahdiwafy.keyvault.common.usecase.GetBrowserExtensionApprovalWindow
import com.mahdiwafy.keyvault.common.usecase.GetBrowserExtensionEnabled
import com.mahdiwafy.keyvault.common.usecase.GetBrowserExtensionRemovedConnectors
import com.mahdiwafy.keyvault.common.usecase.GetBrowserExtensionWebSocket
import com.mahdiwafy.keyvault.common.usecase.GetAutofillDefaultMatchDetection
import com.mahdiwafy.keyvault.common.usecase.GetAutofillInlineSuggestions
import com.mahdiwafy.keyvault.common.usecase.GetAutofillKeyboardMoveToNextField
import com.mahdiwafy.keyvault.common.usecase.GetAutofillKeyboardSwitchBack
import com.mahdiwafy.keyvault.common.usecase.GetAutofillManualSelection
import com.mahdiwafy.keyvault.common.usecase.GetAutofillPasskeysEnabled
import com.mahdiwafy.keyvault.common.usecase.GetAutofillRespectAutofillOff
import com.mahdiwafy.keyvault.common.usecase.GetAutofillSaveRequest
import com.mahdiwafy.keyvault.common.usecase.GetAutofillSaveUri
import com.mahdiwafy.keyvault.common.usecase.GetAutotypeSpeed
import com.mahdiwafy.keyvault.common.usecase.GetCanWrite
import com.mahdiwafy.keyvault.common.usecase.GetCheckPasskeys
import com.mahdiwafy.keyvault.common.usecase.GetCheckPinPasswords
import com.mahdiwafy.keyvault.common.usecase.GetCheckPwnedServices
import com.mahdiwafy.keyvault.common.usecase.GetCheckTwoFA
import com.mahdiwafy.keyvault.common.usecase.GetCliApprovalTimeout
import com.mahdiwafy.keyvault.common.usecase.GetCliApprovalWindow
import com.mahdiwafy.keyvault.common.usecase.GetAgentHistoryRetention
import com.mahdiwafy.keyvault.common.usecase.GetGeneratorHistoryRetention
import com.mahdiwafy.keyvault.common.usecase.GetHistoryRetentionVariants
import com.mahdiwafy.keyvault.common.usecase.GetAppUpdate
import com.mahdiwafy.keyvault.common.usecase.GetAppUpdateDelay
import com.mahdiwafy.keyvault.common.usecase.GetAppUpdateDelayVariants
import com.mahdiwafy.keyvault.common.usecase.GetAppUpdateLevel
import com.mahdiwafy.keyvault.common.usecase.GetClipboardAutoClear
import com.mahdiwafy.keyvault.common.usecase.GetClipboardAutoClearVariants
import com.mahdiwafy.keyvault.common.usecase.GetClipboardAutoRefresh
import com.mahdiwafy.keyvault.common.usecase.GetClipboardAutoRefreshVariants
import com.mahdiwafy.keyvault.common.usecase.GetCloseToTray
import com.mahdiwafy.keyvault.common.usecase.GetStartInBackground
import com.mahdiwafy.keyvault.common.usecase.GetGlobalShortcuts
import com.mahdiwafy.keyvault.common.usecase.GetColors
import com.mahdiwafy.keyvault.common.usecase.GetColorsVariants
import com.mahdiwafy.keyvault.common.usecase.GetConcealFields
import com.mahdiwafy.keyvault.common.usecase.GetDebugScreenDelay
import com.mahdiwafy.keyvault.common.usecase.GetFont
import com.mahdiwafy.keyvault.common.usecase.GetFontVariants
import com.mahdiwafy.keyvault.common.usecase.GetGpgAgent
import com.mahdiwafy.keyvault.common.usecase.GetGpgAgentApprovalCachePolicy
import com.mahdiwafy.keyvault.common.usecase.GetAgentApprovalTimeoutVariants
import com.mahdiwafy.keyvault.common.usecase.GetEnvironmentsApprovalWindowVariants
import com.mahdiwafy.keyvault.common.usecase.GetEnvironmentsMcpApprovalTimeout
import com.mahdiwafy.keyvault.common.usecase.GetEnvironmentsMcpApprovalWindow
import com.mahdiwafy.keyvault.common.usecase.GetGpgAgentApprovalTimeout
import com.mahdiwafy.keyvault.common.usecase.GetGpgAgentApprovalWindow
import com.mahdiwafy.keyvault.common.usecase.GetGpgAgentApprovalWindowVariants
import com.mahdiwafy.keyvault.common.usecase.GetGpgAgentDisplayKeyNames
import com.mahdiwafy.keyvault.common.usecase.GetGpgAgentFilter
import com.mahdiwafy.keyvault.common.usecase.GetGpgAgentStatus
import com.mahdiwafy.keyvault.common.usecase.GetGravatar
import com.mahdiwafy.keyvault.common.usecase.GetGravatarUrl
import com.mahdiwafy.keyvault.common.usecase.GetInMemoryLogs
import com.mahdiwafy.keyvault.common.usecase.GetInMemoryLogsEnabled
import com.mahdiwafy.keyvault.common.usecase.GetJustDeleteMeByUrl
import com.mahdiwafy.keyvault.common.usecase.GetJustGetMyDataByUrl
import com.mahdiwafy.keyvault.common.usecase.GetKeepScreenOn
import com.mahdiwafy.keyvault.common.usecase.GetLocaleVariants
import com.mahdiwafy.keyvault.common.usecase.GetMarkdown
import com.mahdiwafy.keyvault.common.usecase.GetMinimizeOnCopy
import com.mahdiwafy.keyvault.common.usecase.GetNavAnimation
import com.mahdiwafy.keyvault.common.usecase.GetNavAnimationVariants
import com.mahdiwafy.keyvault.common.usecase.GetNavLabel
import com.mahdiwafy.keyvault.common.usecase.GetOnboardingLastVisitInstant
import com.mahdiwafy.keyvault.common.usecase.GetPasskeyRelayServer
import com.mahdiwafy.keyvault.common.usecase.GetPasskeys
import com.mahdiwafy.keyvault.common.usecase.GetPassphrase
import com.mahdiwafy.keyvault.common.usecase.GetPersistedNavItemsConfig
import com.mahdiwafy.keyvault.common.usecase.GetPinCode
import com.mahdiwafy.keyvault.common.usecase.GetProducts
import com.mahdiwafy.keyvault.common.usecase.GetScreenState
import com.mahdiwafy.keyvault.common.usecase.GetSshAgent
import com.mahdiwafy.keyvault.common.usecase.GetSshAgentApprovalCachePolicy
import com.mahdiwafy.keyvault.common.usecase.GetSshAgentApprovalTimeout
import com.mahdiwafy.keyvault.common.usecase.GetSshAgentApprovalWindow
import com.mahdiwafy.keyvault.common.usecase.GetSshAgentApprovalWindowVariants
import com.mahdiwafy.keyvault.common.usecase.GetSshAgentBookmarksConfig
import com.mahdiwafy.keyvault.common.usecase.GetSshAgentDisplayKeyNames
import com.mahdiwafy.keyvault.common.usecase.GetSshAgentFilter
import com.mahdiwafy.keyvault.common.usecase.GetSshAgentStatus
import com.mahdiwafy.keyvault.common.usecase.GetSubscriptions
import com.mahdiwafy.keyvault.common.usecase.GetTheme
import com.mahdiwafy.keyvault.common.usecase.GetThemeExpressive
import com.mahdiwafy.keyvault.common.usecase.GetThemeUseAmoledDark
import com.mahdiwafy.keyvault.common.usecase.GetThemeVariants
import com.mahdiwafy.keyvault.common.usecase.GetTwoFa
import com.mahdiwafy.keyvault.common.usecase.GetUiScale
import com.mahdiwafy.keyvault.common.usecase.GetUseExternalBrowser
import com.mahdiwafy.keyvault.common.usecase.GetVersionLog
import com.mahdiwafy.keyvault.common.usecase.GetWebDavTransactions
import com.mahdiwafy.keyvault.common.usecase.GetWebsiteIcons
import com.mahdiwafy.keyvault.common.usecase.GetWriteAccess
import com.mahdiwafy.keyvault.common.usecase.PutAllowScreenshots
import com.mahdiwafy.keyvault.common.usecase.PutAllowTwoPanelLayoutInLandscape
import com.mahdiwafy.keyvault.common.usecase.PutAllowTwoPanelLayoutInPortrait
import com.mahdiwafy.keyvault.common.usecase.PutAppIcons
import com.mahdiwafy.keyvault.common.usecase.PutAttachmentsOfflineAll
import com.mahdiwafy.keyvault.common.usecase.PutAttachmentsOfflineMaxSize
import com.mahdiwafy.keyvault.common.usecase.PutAttachmentsOfflineNetwork
import com.mahdiwafy.keyvault.common.usecase.PutAutofillDefaultMatchDetection
import com.mahdiwafy.keyvault.common.usecase.PutAutofillInlineSuggestions
import com.mahdiwafy.keyvault.common.usecase.PutAutofillKeyboardMoveToNextField
import com.mahdiwafy.keyvault.common.usecase.PutAutofillKeyboardSwitchBack
import com.mahdiwafy.keyvault.common.usecase.PutAutofillManualSelection
import com.mahdiwafy.keyvault.common.usecase.PutAutofillPasskeysEnabled
import com.mahdiwafy.keyvault.common.usecase.PutAutofillRespectAutofillOff
import com.mahdiwafy.keyvault.common.usecase.PutAutofillSaveRequest
import com.mahdiwafy.keyvault.common.usecase.PutAutofillSaveUri
import com.mahdiwafy.keyvault.common.usecase.PutAutotypeSpeed
import com.mahdiwafy.keyvault.common.usecase.PutCheckPasskeys
import com.mahdiwafy.keyvault.common.usecase.PutCheckPinPasswords
import com.mahdiwafy.keyvault.common.usecase.PutCheckPwnedServices
import com.mahdiwafy.keyvault.common.usecase.PutCheckTwoFA
import com.mahdiwafy.keyvault.common.usecase.PutCliApprovalTimeout
import com.mahdiwafy.keyvault.common.usecase.PutCliApprovalWindow
import com.mahdiwafy.keyvault.common.usecase.PutAgentHistoryRetention
import com.mahdiwafy.keyvault.common.usecase.PutGeneratorHistoryRetention
import com.mahdiwafy.keyvault.common.usecase.PutAppUpdateDelay
import com.mahdiwafy.keyvault.common.usecase.PutAppUpdateLevel
import com.mahdiwafy.keyvault.common.usecase.PutBrowserExtensionApprovalTimeout
import com.mahdiwafy.keyvault.common.usecase.PutBrowserExtensionApprovalWindow
import com.mahdiwafy.keyvault.common.usecase.PutBrowserExtensionEnabled
import com.mahdiwafy.keyvault.common.usecase.PutBrowserExtensionRemovedConnectors
import com.mahdiwafy.keyvault.common.usecase.PutBrowserExtensionWebSocket
import com.mahdiwafy.keyvault.common.usecase.PutClipboardAutoClear
import com.mahdiwafy.keyvault.common.usecase.PutClipboardAutoRefresh
import com.mahdiwafy.keyvault.common.usecase.PutCloseToTray
import com.mahdiwafy.keyvault.common.usecase.PutStartInBackground
import com.mahdiwafy.keyvault.common.usecase.PutColors
import com.mahdiwafy.keyvault.common.usecase.PutConcealFields
import com.mahdiwafy.keyvault.common.usecase.PutDebugScreenDelay
import com.mahdiwafy.keyvault.common.usecase.PutFont
import com.mahdiwafy.keyvault.common.usecase.PutGpgAgent
import com.mahdiwafy.keyvault.common.usecase.PutGpgAgentApprovalCachePolicy
import com.mahdiwafy.keyvault.common.usecase.PutEnvironmentsMcpApprovalTimeout
import com.mahdiwafy.keyvault.common.usecase.PutEnvironmentsMcpApprovalWindow
import com.mahdiwafy.keyvault.common.usecase.PutGpgAgentApprovalTimeout
import com.mahdiwafy.keyvault.common.usecase.PutGpgAgentApprovalWindow
import com.mahdiwafy.keyvault.common.usecase.PutGpgAgentDisplayKeyNames
import com.mahdiwafy.keyvault.common.usecase.PutGpgAgentFilter
import com.mahdiwafy.keyvault.common.usecase.PutGravatar
import com.mahdiwafy.keyvault.common.usecase.PutInMemoryLogsEnabled
import com.mahdiwafy.keyvault.common.usecase.PutKeepScreenOn
import com.mahdiwafy.keyvault.common.usecase.PutMarkdown
import com.mahdiwafy.keyvault.common.usecase.PutMinimizeOnCopy
import com.mahdiwafy.keyvault.common.usecase.PutNavAnimation
import com.mahdiwafy.keyvault.common.usecase.PutNavItemsConfig
import com.mahdiwafy.keyvault.common.usecase.PutNavLabel
import com.mahdiwafy.keyvault.common.usecase.PutPasskeyRelayServer
import com.mahdiwafy.keyvault.common.usecase.PutOnboardingLastVisitInstant
import com.mahdiwafy.keyvault.common.usecase.PutScreenState
import com.mahdiwafy.keyvault.common.usecase.PutSshAgent
import com.mahdiwafy.keyvault.common.usecase.PutSshAgentApprovalCachePolicy
import com.mahdiwafy.keyvault.common.usecase.PutSshAgentApprovalTimeout
import com.mahdiwafy.keyvault.common.usecase.PutSshAgentApprovalWindow
import com.mahdiwafy.keyvault.common.usecase.PutSshAgentBookmarksConfig
import com.mahdiwafy.keyvault.common.usecase.PutSshAgentDisplayKeyNames
import com.mahdiwafy.keyvault.common.usecase.PutSshAgentFilter
import com.mahdiwafy.keyvault.common.usecase.PutTheme
import com.mahdiwafy.keyvault.common.usecase.PutThemeExpressive
import com.mahdiwafy.keyvault.common.usecase.PutThemeUseAmoledDark
import com.mahdiwafy.keyvault.common.usecase.PutUiScale
import com.mahdiwafy.keyvault.common.usecase.PutUseExternalBrowser
import com.mahdiwafy.keyvault.common.usecase.PutWebDavTransactions
import com.mahdiwafy.keyvault.common.usecase.PutWebsiteIcons
import com.mahdiwafy.keyvault.common.usecase.PutWriteAccess
import com.mahdiwafy.keyvault.common.usecase.impl.GetAllowScreenshotsImpl
import com.mahdiwafy.keyvault.common.usecase.impl.GetAllowScreenshotsVariantsImpl
import com.mahdiwafy.keyvault.common.usecase.impl.GetAllowTwoPanelLayoutInLandscapeImpl
import com.mahdiwafy.keyvault.common.usecase.impl.GetAllowTwoPanelLayoutInPortraitImpl
import com.mahdiwafy.keyvault.common.usecase.impl.GetAppBuildTypeImpl
import com.mahdiwafy.keyvault.common.usecase.impl.GetAppIconsImpl
import com.mahdiwafy.keyvault.common.usecase.impl.GetAppVersionCodeImpl
import com.mahdiwafy.keyvault.common.usecase.impl.GetAppVersionImpl
import com.mahdiwafy.keyvault.common.usecase.impl.GetAppVersionNameImpl
import com.mahdiwafy.keyvault.common.usecase.impl.GetAttachmentsOfflineAllImpl
import com.mahdiwafy.keyvault.common.usecase.impl.GetAttachmentsOfflineMaxSizeImpl
import com.mahdiwafy.keyvault.common.usecase.impl.GetAttachmentsOfflineMaxSizeVariantsImpl
import com.mahdiwafy.keyvault.common.usecase.impl.GetAttachmentsOfflineNetworkImpl
import com.mahdiwafy.keyvault.common.usecase.impl.GetAttachmentsOfflinePolicyImpl
import com.mahdiwafy.keyvault.common.usecase.impl.GetAutofillBlockedUrisExposedImpl
import com.mahdiwafy.keyvault.common.usecase.impl.GetBrowserExtensionApprovalTimeoutImpl
import com.mahdiwafy.keyvault.common.usecase.impl.GetBrowserExtensionApprovalWindowImpl
import com.mahdiwafy.keyvault.common.usecase.impl.GetBrowserExtensionEnabledImpl
import com.mahdiwafy.keyvault.common.usecase.impl.GetBrowserExtensionWebSocketImpl
import com.mahdiwafy.keyvault.common.usecase.impl.GetBrowserExtensionRemovedConnectorsImpl
import com.mahdiwafy.keyvault.common.usecase.impl.GetAutofillDefaultMatchDetectionImpl
import com.mahdiwafy.keyvault.common.usecase.impl.GetAutofillInlineSuggestionsImpl
import com.mahdiwafy.keyvault.common.usecase.impl.GetAutofillKeyboardMoveToNextFieldImpl
import com.mahdiwafy.keyvault.common.usecase.impl.GetAutofillKeyboardSwitchBackImpl
import com.mahdiwafy.keyvault.common.usecase.impl.GetAutofillManualSelectionImpl
import com.mahdiwafy.keyvault.common.usecase.impl.GetAutofillPasskeysEnabledImpl
import com.mahdiwafy.keyvault.common.usecase.impl.GetAutofillRespectAutofillOffImpl
import com.mahdiwafy.keyvault.common.usecase.impl.GetAutofillSaveRequestImpl
import com.mahdiwafy.keyvault.common.usecase.impl.GetAutofillSaveUriImpl
import com.mahdiwafy.keyvault.common.usecase.impl.GetAutotypeSpeedImpl
import com.mahdiwafy.keyvault.common.usecase.impl.GetCanWriteImpl
import com.mahdiwafy.keyvault.common.usecase.impl.GetCheckPasskeysImpl
import com.mahdiwafy.keyvault.common.usecase.impl.GetCheckPinPasswordsImpl
import com.mahdiwafy.keyvault.common.usecase.impl.GetCheckPwnedServicesImpl
import com.mahdiwafy.keyvault.common.usecase.impl.GetCheckTwoFAImpl
import com.mahdiwafy.keyvault.common.usecase.impl.GetCliApprovalTimeoutImpl
import com.mahdiwafy.keyvault.common.usecase.impl.GetCliApprovalWindowImpl
import com.mahdiwafy.keyvault.common.usecase.impl.GetAgentHistoryRetentionImpl
import com.mahdiwafy.keyvault.common.usecase.impl.GetGeneratorHistoryRetentionImpl
import com.mahdiwafy.keyvault.common.usecase.impl.GetHistoryRetentionVariantsImpl
import com.mahdiwafy.keyvault.common.usecase.impl.GetAppUpdateDelayImpl
import com.mahdiwafy.keyvault.common.usecase.impl.GetAppUpdateDelayVariantsImpl
import com.mahdiwafy.keyvault.common.usecase.impl.GetAppUpdateImpl
import com.mahdiwafy.keyvault.common.usecase.impl.GetAppUpdateLevelImpl
import com.mahdiwafy.keyvault.common.usecase.impl.GetClipboardAutoClearImpl
import com.mahdiwafy.keyvault.common.usecase.impl.GetClipboardAutoClearVariantsImpl
import com.mahdiwafy.keyvault.common.usecase.impl.GetClipboardAutoRefreshImpl
import com.mahdiwafy.keyvault.common.usecase.impl.GetClipboardAutoRefreshVariantsImpl
import com.mahdiwafy.keyvault.common.usecase.impl.GetCloseToTrayImpl
import com.mahdiwafy.keyvault.common.usecase.impl.GetStartInBackgroundImpl
import com.mahdiwafy.keyvault.common.usecase.impl.GetGlobalShortcutsImpl
import com.mahdiwafy.keyvault.common.usecase.impl.GetColorsImpl
import com.mahdiwafy.keyvault.common.usecase.impl.GetColorsVariantsImpl
import com.mahdiwafy.keyvault.common.usecase.impl.GetConcealFieldsImpl
import com.mahdiwafy.keyvault.common.usecase.impl.GetDebugScreenDelayImpl
import com.mahdiwafy.keyvault.common.usecase.impl.GetFontImpl
import com.mahdiwafy.keyvault.common.usecase.impl.GetFontVariantsImpl
import com.mahdiwafy.keyvault.common.usecase.impl.GetGpgAgentApprovalCachePolicyImpl
import com.mahdiwafy.keyvault.common.usecase.impl.GetAgentApprovalTimeoutVariantsImpl
import com.mahdiwafy.keyvault.common.usecase.impl.GetEnvironmentsApprovalWindowVariantsImpl
import com.mahdiwafy.keyvault.common.usecase.impl.GetEnvironmentsMcpApprovalTimeoutImpl
import com.mahdiwafy.keyvault.common.usecase.impl.GetEnvironmentsMcpApprovalWindowImpl
import com.mahdiwafy.keyvault.common.usecase.impl.GetGpgAgentApprovalTimeoutImpl
import com.mahdiwafy.keyvault.common.usecase.impl.GetGpgAgentApprovalWindowImpl
import com.mahdiwafy.keyvault.common.usecase.impl.GetGpgAgentApprovalWindowVariantsImpl
import com.mahdiwafy.keyvault.common.usecase.impl.GetGpgAgentDisplayKeyNamesImpl
import com.mahdiwafy.keyvault.common.usecase.impl.GetGpgAgentFilterImpl
import com.mahdiwafy.keyvault.common.usecase.impl.GetGpgAgentImpl
import com.mahdiwafy.keyvault.common.usecase.impl.GetGpgAgentStatusImpl
import com.mahdiwafy.keyvault.common.usecase.impl.GetGravatarImpl
import com.mahdiwafy.keyvault.common.usecase.impl.GetGravatarUrlImpl
import com.mahdiwafy.keyvault.common.usecase.impl.GetInMemoryLogsEnabledImpl
import com.mahdiwafy.keyvault.common.usecase.impl.GetInMemoryLogsImpl
import com.mahdiwafy.keyvault.common.usecase.impl.GetJustDeleteMeByUrlImpl
import com.mahdiwafy.keyvault.common.usecase.impl.GetJustGetMyDataByUrlImpl
import com.mahdiwafy.keyvault.common.usecase.impl.GetKeepScreenOnImpl
import com.mahdiwafy.keyvault.common.usecase.impl.GetLocaleVariantsImpl
import com.mahdiwafy.keyvault.common.usecase.impl.GetMarkdownImpl
import com.mahdiwafy.keyvault.common.usecase.impl.GetMinimizeOnCopyImpl
import com.mahdiwafy.keyvault.common.usecase.impl.GetNavAnimationImpl
import com.mahdiwafy.keyvault.common.usecase.impl.GetNavAnimationVariantsImpl
import com.mahdiwafy.keyvault.common.usecase.impl.GetNavLabelImpl
import com.mahdiwafy.keyvault.common.usecase.impl.GetOnboardingLastVisitInstantImpl
import com.mahdiwafy.keyvault.common.usecase.impl.GetPasskeyRelayServerImpl
import com.mahdiwafy.keyvault.common.usecase.impl.GetPasskeysImpl
import com.mahdiwafy.keyvault.common.usecase.impl.GetPersistedNavItemsConfigImpl
import com.mahdiwafy.keyvault.common.usecase.impl.GetPinCodeImpl
import com.mahdiwafy.keyvault.common.usecase.impl.GetProductsImpl
import com.mahdiwafy.keyvault.common.usecase.impl.GetScreenStateImpl
import com.mahdiwafy.keyvault.common.usecase.impl.GetSshAgentApprovalCachePolicyImpl
import com.mahdiwafy.keyvault.common.usecase.impl.GetSshAgentApprovalTimeoutImpl
import com.mahdiwafy.keyvault.common.usecase.impl.GetSshAgentApprovalWindowImpl
import com.mahdiwafy.keyvault.common.usecase.impl.GetSshAgentApprovalWindowVariantsImpl
import com.mahdiwafy.keyvault.common.usecase.impl.GetSshAgentBookmarksConfigImpl
import com.mahdiwafy.keyvault.common.usecase.impl.GetSshAgentDisplayKeyNamesImpl
import com.mahdiwafy.keyvault.common.usecase.impl.GetSshAgentFilterImpl
import com.mahdiwafy.keyvault.common.usecase.impl.GetSshAgentImpl
import com.mahdiwafy.keyvault.common.usecase.impl.GetSshAgentStatusImpl
import com.mahdiwafy.keyvault.common.usecase.impl.GetSubscriptionsImpl
import com.mahdiwafy.keyvault.common.usecase.impl.GetThemeExpressiveImpl
import com.mahdiwafy.keyvault.common.usecase.impl.GetThemeImpl
import com.mahdiwafy.keyvault.common.usecase.impl.GetThemeUseAmoledDarkImpl
import com.mahdiwafy.keyvault.common.usecase.impl.GetThemeVariantsImpl
import com.mahdiwafy.keyvault.common.usecase.impl.GetTwoFaImpl
import com.mahdiwafy.keyvault.common.usecase.impl.GetUiScaleImpl
import com.mahdiwafy.keyvault.common.usecase.impl.GetUseExternalBrowserImpl
import com.mahdiwafy.keyvault.common.usecase.impl.GetVersionLogImpl
import com.mahdiwafy.keyvault.common.usecase.impl.GetWebDavTransactionsImpl
import com.mahdiwafy.keyvault.common.usecase.impl.GetWebsiteIconsImpl
import com.mahdiwafy.keyvault.common.usecase.impl.GetWriteAccessImpl
import com.mahdiwafy.keyvault.common.usecase.impl.PasswordGeneratorDiceware
import com.mahdiwafy.keyvault.common.usecase.impl.PutAllowScreenshotsImpl
import com.mahdiwafy.keyvault.common.usecase.impl.PutAllowTwoPanelLayoutInLandscapeImpl
import com.mahdiwafy.keyvault.common.usecase.impl.PutAllowTwoPanelLayoutInPortraitImpl
import com.mahdiwafy.keyvault.common.usecase.impl.PutAppIconsImpl
import com.mahdiwafy.keyvault.common.usecase.impl.PutAttachmentsOfflineAllImpl
import com.mahdiwafy.keyvault.common.usecase.impl.PutAttachmentsOfflineMaxSizeImpl
import com.mahdiwafy.keyvault.common.usecase.impl.PutAttachmentsOfflineNetworkImpl
import com.mahdiwafy.keyvault.common.usecase.impl.PutAutofillDefaultMatchDetectionImpl
import com.mahdiwafy.keyvault.common.usecase.impl.PutAutofillInlineSuggestionsImpl
import com.mahdiwafy.keyvault.common.usecase.impl.PutAutofillKeyboardMoveToNextFieldImpl
import com.mahdiwafy.keyvault.common.usecase.impl.PutAutofillKeyboardSwitchBackImpl
import com.mahdiwafy.keyvault.common.usecase.impl.PutAutofillManualSelectionImpl
import com.mahdiwafy.keyvault.common.usecase.impl.PutAutofillPasskeysEnabledImpl
import com.mahdiwafy.keyvault.common.usecase.impl.PutAutofillRespectAutofillOffImpl
import com.mahdiwafy.keyvault.common.usecase.impl.PutAutofillSaveRequestImpl
import com.mahdiwafy.keyvault.common.usecase.impl.PutAutofillSaveUriImpl
import com.mahdiwafy.keyvault.common.usecase.impl.PutAutotypeSpeedImpl
import com.mahdiwafy.keyvault.common.usecase.impl.PutCheckPasskeysImpl
import com.mahdiwafy.keyvault.common.usecase.impl.PutCheckPinPasswordsImpl
import com.mahdiwafy.keyvault.common.usecase.impl.PutCheckPwnedServicesImpl
import com.mahdiwafy.keyvault.common.usecase.impl.PutCheckTwoFAImpl
import com.mahdiwafy.keyvault.common.usecase.impl.PutCliApprovalTimeoutImpl
import com.mahdiwafy.keyvault.common.usecase.impl.PutCliApprovalWindowImpl
import com.mahdiwafy.keyvault.common.usecase.impl.PutAgentHistoryRetentionImpl
import com.mahdiwafy.keyvault.common.usecase.impl.PutGeneratorHistoryRetentionImpl
import com.mahdiwafy.keyvault.common.usecase.impl.PutAppUpdateDelayImpl
import com.mahdiwafy.keyvault.common.usecase.impl.PutAppUpdateLevelImpl
import com.mahdiwafy.keyvault.common.usecase.impl.PutBrowserExtensionApprovalTimeoutImpl
import com.mahdiwafy.keyvault.common.usecase.impl.PutBrowserExtensionApprovalWindowImpl
import com.mahdiwafy.keyvault.common.usecase.impl.PutBrowserExtensionEnabledImpl
import com.mahdiwafy.keyvault.common.usecase.impl.PutBrowserExtensionWebSocketImpl
import com.mahdiwafy.keyvault.common.usecase.impl.PutBrowserExtensionRemovedConnectorsImpl
import com.mahdiwafy.keyvault.common.usecase.impl.PutClipboardAutoClearImpl
import com.mahdiwafy.keyvault.common.usecase.impl.PutClipboardAutoRefreshImpl
import com.mahdiwafy.keyvault.common.usecase.impl.PutCloseToTrayImpl
import com.mahdiwafy.keyvault.common.usecase.impl.PutStartInBackgroundImpl
import com.mahdiwafy.keyvault.common.usecase.impl.PutColorsImpl
import com.mahdiwafy.keyvault.common.usecase.impl.PutConcealFieldsImpl
import com.mahdiwafy.keyvault.common.usecase.impl.PutDebugScreenDelayImpl
import com.mahdiwafy.keyvault.common.usecase.impl.PutFontImpl
import com.mahdiwafy.keyvault.common.usecase.impl.PutGpgAgentApprovalCachePolicyImpl
import com.mahdiwafy.keyvault.common.usecase.impl.PutEnvironmentsMcpApprovalTimeoutImpl
import com.mahdiwafy.keyvault.common.usecase.impl.PutEnvironmentsMcpApprovalWindowImpl
import com.mahdiwafy.keyvault.common.usecase.impl.PutGpgAgentApprovalTimeoutImpl
import com.mahdiwafy.keyvault.common.usecase.impl.PutGpgAgentApprovalWindowImpl
import com.mahdiwafy.keyvault.common.usecase.impl.PutGpgAgentDisplayKeyNamesImpl
import com.mahdiwafy.keyvault.common.usecase.impl.PutGpgAgentFilterImpl
import com.mahdiwafy.keyvault.common.usecase.impl.PutGpgAgentImpl
import com.mahdiwafy.keyvault.common.usecase.impl.PutGravatarImpl
import com.mahdiwafy.keyvault.common.usecase.impl.PutInMemoryLogsEnabledImpl
import com.mahdiwafy.keyvault.common.usecase.impl.PutKeepScreenOnImpl
import com.mahdiwafy.keyvault.common.usecase.impl.PutMarkdownImpl
import com.mahdiwafy.keyvault.common.usecase.impl.PutMinimizeOnCopyImpl
import com.mahdiwafy.keyvault.common.usecase.impl.PutNavAnimationImpl
import com.mahdiwafy.keyvault.common.usecase.impl.PutNavItemsConfigImpl
import com.mahdiwafy.keyvault.common.usecase.impl.PutNavLabelImpl
import com.mahdiwafy.keyvault.common.usecase.impl.PutPasskeyRelayServerImpl
import com.mahdiwafy.keyvault.common.usecase.impl.PutOnboardingLastVisitInstantImpl
import com.mahdiwafy.keyvault.common.usecase.impl.PutScreenStateImpl
import com.mahdiwafy.keyvault.common.usecase.impl.PutSshAgentApprovalCachePolicyImpl
import com.mahdiwafy.keyvault.common.usecase.impl.PutSshAgentApprovalTimeoutImpl
import com.mahdiwafy.keyvault.common.usecase.impl.PutSshAgentApprovalWindowImpl
import com.mahdiwafy.keyvault.common.usecase.impl.PutSshAgentBookmarksConfigImpl
import com.mahdiwafy.keyvault.common.usecase.impl.PutSshAgentDisplayKeyNamesImpl
import com.mahdiwafy.keyvault.common.usecase.impl.PutSshAgentFilterImpl
import com.mahdiwafy.keyvault.common.usecase.impl.PutSshAgentImpl
import com.mahdiwafy.keyvault.common.usecase.impl.PutThemeExpressiveImpl
import com.mahdiwafy.keyvault.common.usecase.impl.PutThemeImpl
import com.mahdiwafy.keyvault.common.usecase.impl.PutThemeUseAmoledDarkImpl
import com.mahdiwafy.keyvault.common.usecase.impl.PutUiScaleImpl
import com.mahdiwafy.keyvault.common.usecase.impl.PutUserExternalBrowserImpl
import com.mahdiwafy.keyvault.common.usecase.impl.PutWebDavTransactionsImpl
import com.mahdiwafy.keyvault.common.usecase.impl.PutWebsiteIconsImpl
import com.mahdiwafy.keyvault.common.usecase.impl.PutWriteAccessImpl
import org.koin.dsl.bind
import org.koin.dsl.module
import org.koin.plugin.module.dsl.factory
import org.koin.plugin.module.dsl.single

internal class ApplicationSettingsModule {
    val module = module {
        single<GetTwoFaImpl>() bind GetTwoFa::class

        single<GetPasskeysImpl>() bind GetPasskeys::class
        single<GetPasskeyRelayServerImpl>() bind GetPasskeyRelayServer::class

        single<GetPinCodeImpl>() bind GetPinCode::class

        single<GetScreenStateImpl>() bind GetScreenState::class

        single<GetConcealFieldsImpl>() bind GetConcealFields::class

        single<GetKeepScreenOnImpl>() bind GetKeepScreenOn::class

        single<GetAutofillBlockedUrisExposedImpl>() bind GetAutofillBlockedUrisExposed::class

        single<GetAutofillDefaultMatchDetectionImpl>() bind GetAutofillDefaultMatchDetection::class

        single<GetAutofillInlineSuggestionsImpl>() bind GetAutofillInlineSuggestions::class

        single<GetAutofillKeyboardMoveToNextFieldImpl>() bind GetAutofillKeyboardMoveToNextField::class

        single<GetAutofillKeyboardSwitchBackImpl>() bind GetAutofillKeyboardSwitchBack::class

        single<GetAutofillManualSelectionImpl>() bind GetAutofillManualSelection::class

        single<GetAutofillRespectAutofillOffImpl>() bind GetAutofillRespectAutofillOff::class

        single<GetAutofillPasskeysEnabledImpl>() bind GetAutofillPasskeysEnabled::class

        single<GetAutofillSaveRequestImpl>() bind GetAutofillSaveRequest::class

        single<GetAutofillSaveUriImpl>() bind GetAutofillSaveUri::class

        single<GetCheckPwnedServicesImpl>() bind GetCheckPwnedServices::class

        single<GetCheckTwoFAImpl>() bind GetCheckTwoFA::class

        single<GetCheckPinPasswordsImpl>() bind GetCheckPinPasswords::class

        single<GetCheckPasskeysImpl>() bind GetCheckPasskeys::class

        single<PutCheckPwnedServicesImpl>() bind PutCheckPwnedServices::class

        single<PutCheckTwoFAImpl>() bind PutCheckTwoFA::class

        single<PutCheckPinPasswordsImpl>() bind PutCheckPinPasswords::class

        single<PutCheckPasskeysImpl>() bind PutCheckPasskeys::class

        single<PutKeepScreenOnImpl>() bind PutKeepScreenOn::class

        single<PutNavAnimationImpl>() bind PutNavAnimation::class

        single<PutNavLabelImpl>() bind PutNavLabel::class
        single<PutPasskeyRelayServerImpl>() bind PutPasskeyRelayServer::class

        single<PutNavItemsConfigImpl>() bind PutNavItemsConfig::class

        single<PutThemeImpl>() bind PutTheme::class

        single<PutThemeUseAmoledDarkImpl>() bind PutThemeUseAmoledDark::class

        single<PutThemeExpressiveImpl>() bind PutThemeExpressive::class

        single<PutColorsImpl>() bind PutColors::class

        single<PutScreenStateImpl>() bind PutScreenState::class

        single<PutSshAgentImpl>() bind PutSshAgent::class

        single<PutSshAgentApprovalWindowImpl>() bind PutSshAgentApprovalWindow::class

        single<PutSshAgentApprovalTimeoutImpl>() bind PutSshAgentApprovalTimeout::class

        single<PutSshAgentApprovalCachePolicyImpl>() bind PutSshAgentApprovalCachePolicy::class

        single<PutSshAgentDisplayKeyNamesImpl>() bind PutSshAgentDisplayKeyNames::class

        single<PutSshAgentBookmarksConfigImpl>() bind PutSshAgentBookmarksConfig::class

        single<PutSshAgentFilterImpl>() bind PutSshAgentFilter::class

        single<GetSshAgentImpl>() bind GetSshAgent::class

        single<GetSshAgentApprovalWindowImpl>() bind GetSshAgentApprovalWindow::class

        single<GetSshAgentApprovalTimeoutImpl>() bind GetSshAgentApprovalTimeout::class

        single<GetSshAgentApprovalCachePolicyImpl>() bind GetSshAgentApprovalCachePolicy::class

        single<GetSshAgentApprovalWindowVariantsImpl>() bind GetSshAgentApprovalWindowVariants::class

        single<GetSshAgentDisplayKeyNamesImpl>() bind GetSshAgentDisplayKeyNames::class

        single<GetSshAgentBookmarksConfigImpl>() bind GetSshAgentBookmarksConfig::class

        single<GetSshAgentFilterImpl>() bind GetSshAgentFilter::class

        single<GetSshAgentStatusImpl>() bind GetSshAgentStatus::class

        single<PutGpgAgentImpl>() bind PutGpgAgent::class

        single<PutBrowserExtensionEnabledImpl>() bind PutBrowserExtensionEnabled::class

        single<PutBrowserExtensionWebSocketImpl>() bind PutBrowserExtensionWebSocket::class

        single<PutBrowserExtensionRemovedConnectorsImpl>() bind PutBrowserExtensionRemovedConnectors::class

        single<PutGpgAgentApprovalWindowImpl>() bind PutGpgAgentApprovalWindow::class

        single<PutGpgAgentApprovalTimeoutImpl>() bind PutGpgAgentApprovalTimeout::class

        single<PutGpgAgentApprovalCachePolicyImpl>() bind PutGpgAgentApprovalCachePolicy::class

        single<PutGpgAgentDisplayKeyNamesImpl>() bind PutGpgAgentDisplayKeyNames::class

        single<PutGpgAgentFilterImpl>() bind PutGpgAgentFilter::class

        single<GetGpgAgentImpl>() bind GetGpgAgent::class

        single<GetBrowserExtensionEnabledImpl>() bind GetBrowserExtensionEnabled::class

        single<GetBrowserExtensionWebSocketImpl>() bind GetBrowserExtensionWebSocket::class

        single<GetBrowserExtensionRemovedConnectorsImpl>() bind GetBrowserExtensionRemovedConnectors::class

        single<GetGpgAgentApprovalWindowImpl>() bind GetGpgAgentApprovalWindow::class

        single<GetGpgAgentApprovalTimeoutImpl>() bind GetGpgAgentApprovalTimeout::class

        single<GetGpgAgentApprovalCachePolicyImpl>() bind GetGpgAgentApprovalCachePolicy::class

        single<GetGpgAgentApprovalWindowVariantsImpl>() bind GetGpgAgentApprovalWindowVariants::class

        single<PutEnvironmentsMcpApprovalWindowImpl>() bind PutEnvironmentsMcpApprovalWindow::class

        single<PutEnvironmentsMcpApprovalTimeoutImpl>() bind PutEnvironmentsMcpApprovalTimeout::class

        single<GetEnvironmentsMcpApprovalWindowImpl>() bind GetEnvironmentsMcpApprovalWindow::class

        single<GetEnvironmentsMcpApprovalTimeoutImpl>() bind GetEnvironmentsMcpApprovalTimeout::class

        single<PutCliApprovalWindowImpl>() bind PutCliApprovalWindow::class

        single<PutCliApprovalTimeoutImpl>() bind PutCliApprovalTimeout::class

        single<GetCliApprovalWindowImpl>() bind GetCliApprovalWindow::class

        single<GetCliApprovalTimeoutImpl>() bind GetCliApprovalTimeout::class

        single<PutBrowserExtensionApprovalWindowImpl>() bind PutBrowserExtensionApprovalWindow::class

        single<PutBrowserExtensionApprovalTimeoutImpl>() bind PutBrowserExtensionApprovalTimeout::class

        single<GetBrowserExtensionApprovalWindowImpl>() bind GetBrowserExtensionApprovalWindow::class

        single<GetBrowserExtensionApprovalTimeoutImpl>() bind GetBrowserExtensionApprovalTimeout::class

        single<GetEnvironmentsApprovalWindowVariantsImpl>() bind GetEnvironmentsApprovalWindowVariants::class

        single<GetAgentApprovalTimeoutVariantsImpl>() bind GetAgentApprovalTimeoutVariants::class

        single<GetGpgAgentDisplayKeyNamesImpl>() bind GetGpgAgentDisplayKeyNames::class

        single<GetGpgAgentFilterImpl>() bind GetGpgAgentFilter::class

        single<GetGpgAgentStatusImpl>() bind GetGpgAgentStatus::class

        single<GetAllowScreenshotsImpl>() bind GetAllowScreenshots::class

        single<GetAllowTwoPanelLayoutInLandscapeImpl>() bind GetAllowTwoPanelLayoutInLandscape::class

        single<GetAllowTwoPanelLayoutInPortraitImpl>() bind GetAllowTwoPanelLayoutInPortrait::class

        single<PutAllowScreenshotsImpl>() bind PutAllowScreenshots::class

        single<GetUseExternalBrowserImpl>() bind GetUseExternalBrowser::class

        single<PutUserExternalBrowserImpl>() bind PutUseExternalBrowser::class

        single<GetGlobalShortcutsImpl>() bind GetGlobalShortcuts::class

        single<GetCloseToTrayImpl>() bind GetCloseToTray::class

        single<GetStartInBackgroundImpl>() bind GetStartInBackground::class

        single<PutCloseToTrayImpl>() bind PutCloseToTray::class

        single<PutStartInBackgroundImpl>() bind PutStartInBackground::class

        single<GetMinimizeOnCopyImpl>() bind GetMinimizeOnCopy::class

        single<PutMinimizeOnCopyImpl>() bind PutMinimizeOnCopy::class

        single<GetUiScaleImpl>() bind GetUiScale::class

        single<PutUiScaleImpl>() bind PutUiScale::class

        single<PutAllowTwoPanelLayoutInLandscapeImpl>() bind PutAllowTwoPanelLayoutInLandscape::class

        single<PutAllowTwoPanelLayoutInPortraitImpl>() bind PutAllowTwoPanelLayoutInPortrait::class

        single<PutAutofillDefaultMatchDetectionImpl>() bind PutAutofillDefaultMatchDetection::class

        single<PutAutofillInlineSuggestionsImpl>() bind PutAutofillInlineSuggestions::class

        single<PutAutofillKeyboardMoveToNextFieldImpl>() bind PutAutofillKeyboardMoveToNextField::class

        single<PutAutofillKeyboardSwitchBackImpl>() bind PutAutofillKeyboardSwitchBack::class

        single<PutAutofillManualSelectionImpl>() bind PutAutofillManualSelection::class

        single<PutAutofillRespectAutofillOffImpl>() bind PutAutofillRespectAutofillOff::class

        single<PutAutofillPasskeysEnabledImpl>() bind PutAutofillPasskeysEnabled::class

        single<PutAutofillSaveRequestImpl>() bind PutAutofillSaveRequest::class

        single<PutAutofillSaveUriImpl>() bind PutAutofillSaveUri::class

        single<GetThemeVariantsImpl>() bind GetThemeVariants::class

        single<GetColorsVariantsImpl>() bind GetColorsVariants::class

        single<GetNavAnimationImpl>() bind GetNavAnimation::class

        single<GetNavLabelImpl>() bind GetNavLabel::class

        single<GetPersistedNavItemsConfigImpl>() bind GetPersistedNavItemsConfig::class

        single<GetNavAnimationVariantsImpl>() bind GetNavAnimationVariants::class

        single<GetFontImpl>() bind GetFont::class

        single<GetFontVariantsImpl>() bind GetFontVariants::class

        single<PutFontImpl>() bind PutFont::class

        single<GetLocaleVariantsImpl>() bind GetLocaleVariants::class

        single<GetThemeImpl>() bind GetTheme::class

        single<GetThemeUseAmoledDarkImpl>() bind GetThemeUseAmoledDark::class

        single<GetThemeExpressiveImpl>() bind GetThemeExpressive::class

        single<GetColorsImpl>() bind GetColors::class

        single<GetSubscriptionsImpl>() bind GetSubscriptions::class

        single<GetProductsImpl>() bind GetProducts::class

        single<GetCanWriteImpl>() bind GetCanWrite::class

        single<PutConcealFieldsImpl>() bind PutConcealFields::class

        single<PutClipboardAutoRefreshImpl>() bind PutClipboardAutoRefresh::class

        single<PutClipboardAutoClearImpl>() bind PutClipboardAutoClear::class

        single<GetClipboardAutoClearImpl>() bind GetClipboardAutoClear::class

        single<GetClipboardAutoClearVariantsImpl>() bind GetClipboardAutoClearVariants::class

        single<GetAgentHistoryRetentionImpl>() bind GetAgentHistoryRetention::class

        single<GetGeneratorHistoryRetentionImpl>() bind GetGeneratorHistoryRetention::class

        single<GetHistoryRetentionVariantsImpl>() bind GetHistoryRetentionVariants::class

        single<PutAgentHistoryRetentionImpl>() bind PutAgentHistoryRetention::class

        single<PutGeneratorHistoryRetentionImpl>() bind PutGeneratorHistoryRetention::class

        single<GetAppUpdateLevelImpl>() bind GetAppUpdateLevel::class

        single<PutAppUpdateLevelImpl>() bind PutAppUpdateLevel::class

        single<GetAppUpdateDelayImpl>() bind GetAppUpdateDelay::class

        single<PutAppUpdateDelayImpl>() bind PutAppUpdateDelay::class

        single<GetAppUpdateDelayVariantsImpl>() bind GetAppUpdateDelayVariants::class

        single<GetAppUpdate> {
            GetAppUpdateImpl(
                settingsReadRepository = get(),
                getAppUpdateLevel = get(),
                getAppUpdateDelay = get(),
                appDistribution = get(),
            )
        }

        single<GetClipboardAutoRefreshImpl>() bind GetClipboardAutoRefresh::class

        single<GetClipboardAutoRefreshVariantsImpl>() bind GetClipboardAutoRefreshVariants::class

        single<GetAllowScreenshotsVariantsImpl>() bind GetAllowScreenshotsVariants::class

        single<GetWriteAccessImpl>() bind GetWriteAccess::class

        single<GetDebugScreenDelayImpl>() bind GetDebugScreenDelay::class

        single<GetAppIconsImpl>() bind GetAppIcons::class

        single<GetWebsiteIconsImpl>() bind GetWebsiteIcons::class

        single<GetMarkdownImpl>() bind GetMarkdown::class

        single<GetWebDavTransactionsImpl>() bind GetWebDavTransactions::class

        single<GetAttachmentsOfflineAllImpl>() bind GetAttachmentsOfflineAll::class

        single<GetAttachmentsOfflineMaxSizeImpl>() bind GetAttachmentsOfflineMaxSize::class

        single<GetAttachmentsOfflineMaxSizeVariantsImpl>() bind GetAttachmentsOfflineMaxSizeVariants::class

        single<GetAttachmentsOfflineNetworkImpl>() bind GetAttachmentsOfflineNetwork::class

        single<GetAttachmentsOfflinePolicyImpl>() bind GetAttachmentsOfflinePolicy::class

        single<GetAutotypeSpeedImpl>() bind GetAutotypeSpeed::class

        single<GetGravatarUrlImpl>() bind GetGravatarUrl::class

        single<GetGravatarImpl>() bind GetGravatar::class

        single<PutGravatarImpl>() bind PutGravatar::class

        single<GetInMemoryLogsEnabledImpl>() bind GetInMemoryLogsEnabled::class

        single<GetInMemoryLogsImpl>() bind GetInMemoryLogs::class

        single<PutInMemoryLogsEnabledImpl>() bind PutInMemoryLogsEnabled::class

        single<InMemoryLogRepositoryImpl>() bind InMemoryLogRepository::class

        single<LogSinkRegistry> {
            LogSinkRegistry(
                listOf(get<InMemoryLogRepository>()) + get<PlatformLogSinkRegistry>().values,
            )
        }

        single<LogRepository> {
            LogRepositoryBridge(
                logRepositoryList = get<LogSinkRegistry>().values,
            )
        }

        single<GetJustDeleteMeByUrlImpl>() bind GetJustDeleteMeByUrl::class

        single<GetJustGetMyDataByUrlImpl>() bind GetJustGetMyDataByUrl::class

        single<PutWriteAccessImpl>() bind PutWriteAccess::class

        single<PutDebugScreenDelayImpl>() bind PutDebugScreenDelay::class

        single<PutAppIconsImpl>() bind PutAppIcons::class

        single<PutWebsiteIconsImpl>() bind PutWebsiteIcons::class

        single<PutMarkdownImpl>() bind PutMarkdown::class

        single<PutWebDavTransactionsImpl>() bind PutWebDavTransactions::class

        single<PutAttachmentsOfflineAllImpl>() bind PutAttachmentsOfflineAll::class

        single<PutAttachmentsOfflineMaxSizeImpl>() bind PutAttachmentsOfflineMaxSize::class

        single<PutAttachmentsOfflineNetworkImpl>() bind PutAttachmentsOfflineNetwork::class

        single<PutAutotypeSpeedImpl>() bind PutAutotypeSpeed::class

        single<PutOnboardingLastVisitInstantImpl>() bind PutOnboardingLastVisitInstant::class

        single<GetOnboardingLastVisitInstantImpl>() bind GetOnboardingLastVisitInstant::class

        single<GetAppVersionImpl>() bind GetAppVersion::class

        single<GetVersionLogImpl>() bind GetVersionLog::class

        single<PasswordGeneratorDiceware>() bind GetPassphrase::class

        single<JustGetMyDataServiceImpl>() bind JustGetMyDataService::class

        single<IdRepository> {
            val store = get<KeyValueStoreFactory>().get(Files.DEVICE_ID)
            IdRepositoryImpl(
                store = store,
            )
        }

        single<StateRepository> {
            val store = get<KeyValueStoreFactory>().get(Files.UI_STATE)
            StateRepositoryImpl(
                store = store,
                json = get(),
            )
        }

        single<GetAppVersionCodeImpl>() bind GetAppVersionCode::class

        single<GetAppVersionNameImpl>() bind GetAppVersionName::class

        single<GetAppBuildTypeImpl>() bind GetAppBuildType::class

        factory<KeyReadRepository> {
            get<KeyRepositoryImpl>()
        }

        factory<KeyReadWriteRepository> {
            get<KeyRepositoryImpl>()
        }

        single {
            SettingsRepositoryImpl(
                store = get<KeyValueStoreFactory>().get(Files.SETTINGS),
                json = get(),
                base64Service = get(),
            )
        }

        factory<SettingsReadRepository> {
            get<SettingsRepositoryImpl>()
        }

        factory<SettingsReadWriteRepository> {
            get<SettingsRepositoryImpl>()
        }

        single<ExposedAccountRepository> {
            ExposedAccountRepositoryImpl(
                exposedDatabaseManager = get(),
                cryptoGenerator = get(),
                dispatcher = databaseDispatcher(),
            )
        }

        single<UrlBlockRepositoryExposed> {
            UrlBlockRepositoryExposed(
                exposedDatabaseManager = get(),
                dispatcher = databaseDispatcher(),
            )
        }
    }
}
