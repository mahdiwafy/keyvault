package com.mahdiwafy.keyvault.di

import com.mahdiwafy.keyvault.common.model.EquivalentDomainsBuilderFactory
import com.mahdiwafy.keyvault.common.model.MasterKey
import com.mahdiwafy.keyvault.common.service.authrequest.AuthRequestRemoteDataSource
import com.mahdiwafy.keyvault.common.service.authrequest.AuthRequestRepository
import com.mahdiwafy.keyvault.common.service.authrequest.impl.AuthRequestRepositoryImpl
import com.mahdiwafy.keyvault.common.service.crypto.GpgKeyExpirationServiceUnsupported
import com.mahdiwafy.keyvault.common.service.filter.AddCipherFilter
import com.mahdiwafy.keyvault.common.service.filter.GetCipherFilters
import com.mahdiwafy.keyvault.common.service.filter.RemoveCipherFilterById
import com.mahdiwafy.keyvault.common.service.filter.RenameCipherFilter
import com.mahdiwafy.keyvault.common.service.filter.impl.AddCipherFilterImpl
import com.mahdiwafy.keyvault.common.service.filter.impl.GetCipherFiltersImpl
import com.mahdiwafy.keyvault.common.service.filter.impl.RemoveCipherFilterByIdImpl
import com.mahdiwafy.keyvault.common.service.filter.impl.RenameCipherFilterImpl
import com.mahdiwafy.keyvault.common.service.history.HistoryRetentionWorker
import com.mahdiwafy.keyvault.common.service.history.impl.HistoryRetentionWorkerImpl
import com.mahdiwafy.keyvault.common.service.gpgkeyserver.GpgKeyserverRefreshWorker
import com.mahdiwafy.keyvault.common.service.gpgkeyserver.impl.GpgKeyserverRefreshWorkerImpl
import com.mahdiwafy.keyvault.common.service.keyvalue.VaultSettingsKeyValueStore
import com.mahdiwafy.keyvault.common.service.keyvalue.impl.SqlDelightVaultSettingsKeyValueStore
import com.mahdiwafy.keyvault.common.service.logging.LogRepository
import com.mahdiwafy.keyvault.common.usecase.AddCipher
import com.mahdiwafy.keyvault.common.usecase.AddCredentialCipher
import com.mahdiwafy.keyvault.common.usecase.AddFolder
import com.mahdiwafy.keyvault.common.usecase.AddPrivilegedApp
import com.mahdiwafy.keyvault.common.usecase.AddSend
import com.mahdiwafy.keyvault.common.usecase.AddUriCipher
import com.mahdiwafy.keyvault.common.usecase.AddUrlBlock
import com.mahdiwafy.keyvault.common.usecase.AddUrlOverride
import com.mahdiwafy.keyvault.common.usecase.ArchiveCipherById
import com.mahdiwafy.keyvault.common.usecase.ChangeCipherNameById
import com.mahdiwafy.keyvault.common.usecase.ChangeCipherPasswordById
import com.mahdiwafy.keyvault.common.usecase.ChangeCipherTotpById
import com.mahdiwafy.keyvault.common.usecase.ChangeCipherTagsById
import com.mahdiwafy.keyvault.common.usecase.ChangeGpgKeyExpirationById
import com.mahdiwafy.keyvault.common.usecase.CheckHibpApiToken
import com.mahdiwafy.keyvault.common.usecase.CipherDuplicatesCheck
import com.mahdiwafy.keyvault.common.usecase.CipherExpiringCheck
import com.mahdiwafy.keyvault.common.usecase.CipherFieldSwitchToggle
import com.mahdiwafy.keyvault.common.usecase.CipherIncompleteCheck
import com.mahdiwafy.keyvault.common.usecase.CommitImportPlan
import com.mahdiwafy.keyvault.common.usecase.CipherMerge
import com.mahdiwafy.keyvault.common.usecase.CipherSshKeyWeakCheck
import com.mahdiwafy.keyvault.common.usecase.CipherToolbox
import com.mahdiwafy.keyvault.common.usecase.CipherToolboxImpl
import com.mahdiwafy.keyvault.common.usecase.CipherUnsecureUrlAutoFix
import com.mahdiwafy.keyvault.common.usecase.CopyCipherById
import com.mahdiwafy.keyvault.common.usecase.FavouriteCipherById
import com.mahdiwafy.keyvault.common.usecase.GetAccountHasError
import com.mahdiwafy.keyvault.common.usecase.GetAccounts
import com.mahdiwafy.keyvault.common.usecase.GetAccountsHasError
import com.mahdiwafy.keyvault.common.usecase.GetAuthRequestById
import com.mahdiwafy.keyvault.common.usecase.GetAuthRequests
import com.mahdiwafy.keyvault.common.usecase.GetCanAddAccount
import com.mahdiwafy.keyvault.common.usecase.GetDefaultDeviceLabel
import com.mahdiwafy.keyvault.common.usecase.GetCipherOpenedCount
import com.mahdiwafy.keyvault.common.usecase.GetCipherSnapshots
import com.mahdiwafy.keyvault.common.usecase.RespondToAuthRequest
import com.mahdiwafy.keyvault.common.usecase.GetCiphers
import com.mahdiwafy.keyvault.common.usecase.GetCollections
import com.mahdiwafy.keyvault.common.usecase.GetEnvSendUrl
import com.mahdiwafy.keyvault.common.usecase.GetEquivalentDomains
import com.mahdiwafy.keyvault.common.usecase.GetFingerprint
import com.mahdiwafy.keyvault.common.usecase.GetFingerprintByAccount
import com.mahdiwafy.keyvault.common.usecase.GetFolderTree
import com.mahdiwafy.keyvault.common.usecase.GetFolderTreeById
import com.mahdiwafy.keyvault.common.usecase.GetFolders
import com.mahdiwafy.keyvault.common.usecase.GetGpgDecryptionKeys
import com.mahdiwafy.keyvault.common.usecase.GetGpgKeyserverState
import com.mahdiwafy.keyvault.common.usecase.GetHibpApiToken
import com.mahdiwafy.keyvault.common.usecase.GetLocalNetworkAccessHint
import com.mahdiwafy.keyvault.common.usecase.GetMetas
import com.mahdiwafy.keyvault.common.usecase.GetNavItemsConfig
import com.mahdiwafy.keyvault.common.usecase.GetNetworkProxy
import com.mahdiwafy.keyvault.common.usecase.GetOrganizations
import com.mahdiwafy.keyvault.common.usecase.GetPrivilegedApps
import com.mahdiwafy.keyvault.common.usecase.GetProfiles
import com.mahdiwafy.keyvault.common.usecase.GetSends
import com.mahdiwafy.keyvault.common.usecase.GetSyncStatus
import com.mahdiwafy.keyvault.common.usecase.GetShouldRequestAppReview
import com.mahdiwafy.keyvault.common.usecase.GetTags
import com.mahdiwafy.keyvault.common.usecase.GetUrlBlocks
import com.mahdiwafy.keyvault.common.usecase.GetUrlOverrides
import com.mahdiwafy.keyvault.common.usecase.GetVaultSearchIndex
import com.mahdiwafy.keyvault.common.usecase.GetVaultSearchQualifierCatalog
import com.mahdiwafy.keyvault.common.usecase.MergeFolderById
import com.mahdiwafy.keyvault.common.usecase.MoveCipherToFolderById
import com.mahdiwafy.keyvault.common.usecase.PatchSendById
import com.mahdiwafy.keyvault.common.usecase.PutAccountColorById
import com.mahdiwafy.keyvault.common.usecase.PutAccountMasterPasswordHintById
import com.mahdiwafy.keyvault.common.usecase.PutAccountNameById
import com.mahdiwafy.keyvault.common.usecase.PutHibpApiToken
import com.mahdiwafy.keyvault.common.usecase.PutNetworkProxy
import com.mahdiwafy.keyvault.common.usecase.PutProfileHidden
import com.mahdiwafy.keyvault.common.usecase.RePromptCipherById
import com.mahdiwafy.keyvault.common.usecase.RefreshAuthRequests
import com.mahdiwafy.keyvault.common.usecase.RefreshGpgPublicKeys
import com.mahdiwafy.keyvault.common.usecase.RemoveAccountById
import com.mahdiwafy.keyvault.common.usecase.RemoveAccounts
import com.mahdiwafy.keyvault.common.usecase.RemoveCipherById
import com.mahdiwafy.keyvault.common.usecase.RemoveFolderById
import com.mahdiwafy.keyvault.common.usecase.RemovePrivilegedAppById
import com.mahdiwafy.keyvault.common.usecase.RemoveSendById
import com.mahdiwafy.keyvault.common.usecase.RemoveUrlBlockById
import com.mahdiwafy.keyvault.common.usecase.RemoveUrlOverrideById
import com.mahdiwafy.keyvault.common.usecase.RenameCollection
import com.mahdiwafy.keyvault.common.usecase.RenameFolderById
import com.mahdiwafy.keyvault.common.usecase.ResolveFolderHierarchyMode
import com.mahdiwafy.keyvault.common.usecase.RestoreCipherById
import com.mahdiwafy.keyvault.common.usecase.RetryCipher
import com.mahdiwafy.keyvault.common.usecase.RotateDeviceIdUseCase
import com.mahdiwafy.keyvault.common.usecase.SendToolbox
import com.mahdiwafy.keyvault.common.usecase.SendToolboxImpl
import com.mahdiwafy.keyvault.common.usecase.TrashCipherByFolderId
import com.mahdiwafy.keyvault.common.usecase.TrashCipherById
import com.mahdiwafy.keyvault.common.usecase.UnarchiveCipherById
import com.mahdiwafy.keyvault.common.usecase.VerifyGpgPublicKey
import com.mahdiwafy.keyvault.common.usecase.WindowCoroutineScope
import com.mahdiwafy.keyvault.common.usecase.impl.AddUrlBlockImpl
import com.mahdiwafy.keyvault.common.usecase.impl.AddUrlOverrideImpl
import com.mahdiwafy.keyvault.common.usecase.impl.CheckHibpApiTokenImpl
import com.mahdiwafy.keyvault.common.usecase.impl.GetSyncStatusImpl
import com.mahdiwafy.keyvault.common.usecase.impl.GetCanAddAccountImpl
import com.mahdiwafy.keyvault.common.usecase.impl.GetDefaultDeviceLabelImpl
import com.mahdiwafy.keyvault.common.usecase.impl.GetEnvSendUrlImpl
import com.mahdiwafy.keyvault.common.usecase.impl.GetGpgDecryptionKeysImpl
import com.mahdiwafy.keyvault.common.usecase.impl.GetGpgKeyserverStateImpl
import com.mahdiwafy.keyvault.common.usecase.impl.GetHibpApiTokenImpl
import com.mahdiwafy.keyvault.common.usecase.impl.GetLocalNetworkAccessHintImpl
import com.mahdiwafy.keyvault.common.usecase.impl.GetNavItemsConfigImpl
import com.mahdiwafy.keyvault.common.usecase.impl.GetNetworkProxyImpl
import com.mahdiwafy.keyvault.common.usecase.impl.GetShouldRequestAppReviewImpl
import com.mahdiwafy.keyvault.common.usecase.impl.GetVaultSearchIndexImpl
import com.mahdiwafy.keyvault.common.usecase.impl.GetVaultSearchQualifierCatalogImpl
import com.mahdiwafy.keyvault.common.usecase.impl.PutHibpApiTokenImpl
import com.mahdiwafy.keyvault.common.usecase.impl.PutNetworkProxyImpl
import com.mahdiwafy.keyvault.common.usecase.impl.VerifyGpgPublicKeyImpl
import com.mahdiwafy.keyvault.common.usecase.impl.WindowCoroutineScopeImpl
import com.mahdiwafy.keyvault.feature.home.vault.search.engine.Bm25SearchScorer
import com.mahdiwafy.keyvault.feature.home.vault.search.engine.DefaultSearchExecutor
import com.mahdiwafy.keyvault.feature.home.vault.search.engine.DefaultSearchTokenizer
import com.mahdiwafy.keyvault.feature.home.vault.search.engine.DefaultVaultSearchIndexBuilder
import com.mahdiwafy.keyvault.feature.home.vault.search.engine.DevVaultSearchTraceSink
import com.mahdiwafy.keyvault.feature.home.vault.search.engine.NoOpVaultSearchTraceSink
import com.mahdiwafy.keyvault.feature.home.vault.search.engine.SearchExecutor
import com.mahdiwafy.keyvault.feature.home.vault.search.engine.SearchScorer
import com.mahdiwafy.keyvault.feature.home.vault.search.engine.SearchTokenizer
import com.mahdiwafy.keyvault.feature.home.vault.search.engine.VaultSearchIndexBuilder
import com.mahdiwafy.keyvault.feature.home.vault.search.engine.VaultSearchTraceSink
import com.mahdiwafy.keyvault.feature.home.vault.search.query.compiler.DefaultVaultSearchQueryCompiler
import com.mahdiwafy.keyvault.feature.home.vault.search.query.compiler.VaultSearchQueryCompiler
import com.mahdiwafy.keyvault.feature.home.vault.search.query.highlight.DefaultVaultSearchQueryHighlighter
import com.mahdiwafy.keyvault.feature.home.vault.search.query.highlight.VaultSearchQueryHighlighter
import com.mahdiwafy.keyvault.feature.home.vault.search.query.lexer.DefaultVaultSearchLexer
import com.mahdiwafy.keyvault.feature.home.vault.search.query.lexer.VaultSearchLexer
import com.mahdiwafy.keyvault.feature.home.vault.search.query.parser.DefaultVaultSearchParser
import com.mahdiwafy.keyvault.feature.home.vault.search.query.parser.VaultSearchParser
import com.mahdiwafy.keyvault.platform.util.isRelease
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.AddCipherImpl
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.CommitImportPlanImpl
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.NativeImportWriter
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.NativeImportWriterImpl
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.AddCredentialCipherImpl
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.AddFolderImpl
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.AddPrivilegedAppImpl
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.AddSendImpl
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.AddUriCipherImpl
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.ArchiveCipherByIdImpl
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.ChangeCipherNameByIdImpl
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.ChangeCipherPasswordByIdImpl
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.ChangeCipherTotpByIdImpl
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.ChangeCipherTagsByIdImpl
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.ChangeGpgKeyExpirationByIdImpl
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.CipherDuplicatesCheckImpl
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.CipherExpiringCheckImpl
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.CipherFieldSwitchToggleImpl
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.CipherIncompleteCheckImpl
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.CipherMergeImpl
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.CipherSshKeyWeakCheckImpl
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.CipherUnsecureUrlAutoFixImpl
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.CopyCipherByIdImpl
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.FavouriteCipherByIdImpl
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.GetAccountHasErrorImpl
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.GetAccountsHasErrorImpl
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.GetAccountsImpl
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.GetAuthRequestByIdImpl
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.GetAuthRequestsImpl
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.GetCipherOpenedCountImpl
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.GetCipherSnapshotsImpl
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.GetCiphersImpl
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.GetCollectionsImpl
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.GetEquivalentDomainsImpl
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.GetFingerprintByAccountImpl
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.GetFingerprintImpl
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.GetFolderTreeByIdImpl
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.GetFolderTreeImpl
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.GetFoldersImpl
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.GetMetasImpl
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.GetOrganizationsImpl
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.GetPrivilegedAppsImpl
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.GetProfilesImpl
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.GetSendsImpl
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.GetTagsImpl
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.GetUrlBlocksImpl
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.GetUrlOverridesImpl
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.MergeFolderByIdImpl
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.MoveCipherToFolderByIdImpl
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.PatchSendByIdImpl
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.BitwardenAuthRequestClient
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.RespondToAuthRequestImpl
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.PutAccountColorByIdImpl
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.PutAccountMasterPasswordHintByIdImpl
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.PutAccountNameByIdImpl
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.PutBitwardenAccountColorByIdImpl
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.PutBitwardenAccountMasterPasswordHintByIdImpl
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.PutBitwardenAccountNameByIdImpl
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.PutKeePassAccountColorById
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.PutKeePassAccountColorByIdImpl
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.PutKeePassAccountMasterPasswordHintById
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.PutKeePassAccountMasterPasswordHintByIdImpl
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.PutKeePassAccountNameById
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.PutKeePassAccountNameByIdImpl
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.PutProfileHiddenImpl
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.RePromptCipherByIdImpl
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.RefreshAuthRequestsImpl
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.RefreshGpgPublicKeysImpl
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.ReconnectKeePassDatabase
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.RepairKeePassAccount
import com.mahdiwafy.keyvault.common.service.googledrive.GoogleDriveAuthService
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.RemoveAccountByIdImpl
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.RemoveAccountsImpl
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.RemoveCipherByIdImpl
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.RemoveFolderByIdImpl
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.RemovePrivilegedAppByIdImpl
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.RemoveSendByIdImpl
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.RemoveUrlBlockByIdImpl
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.RemoveUrlOverrideByIdImpl
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.RenameFolderByIdImpl
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.ResolveFolderHierarchyModeImpl
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.RestoreCipherByIdImpl
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.RetryCipherImpl
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.TrashCipherByFolderIdImpl
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.TrashCipherByIdImpl
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.UnarchiveCipherByIdImpl
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.internal.AddAccount
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.internal.AddAccountImpl
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.internal.AddKeePassAccount
import com.mahdiwafy.keyvault.provider.nativeaccount.people.NativeDevicePresence
import com.mahdiwafy.keyvault.provider.nativeaccount.sync.NativeSyncFailures
import com.mahdiwafy.keyvault.provider.nativeaccount.usecase.AddNativeAccountImpl
import com.mahdiwafy.keyvault.provider.nativeaccount.usecase.RenameCollectionImpl
import kotlin.time.Clock
import com.mahdiwafy.keyvault.common.usecase.AddNativeAccount
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.internal.AddKeePassAccountImpl
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.internal.BitwardenSsoService
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.internal.ImportCompanionBitwardenAccount
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.internal.ImportCompanionBitwardenAccountImpl
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.internal.ImportCompanionKeePassAccountImpl
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.internal.ImportCompanionKeePassAccountUseCase
import com.mahdiwafy.keyvault.common.usecase.GetKeyVaultDevices
import com.mahdiwafy.keyvault.common.usecase.GetKeyVaultNetworkSettings
import com.mahdiwafy.keyvault.common.usecase.GetKeyVaultSyncStatus
import com.mahdiwafy.keyvault.common.usecase.LeaveKeyVaultGroup
import com.mahdiwafy.keyvault.common.usecase.PutKeyVaultDeviceLabel
import com.mahdiwafy.keyvault.common.usecase.PutKeyVaultNetworkSettings
import com.mahdiwafy.keyvault.common.usecase.RevokeKeyVaultDevice
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.GetKeyVaultDevicesImpl
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.GetKeyVaultNetworkSettingsImpl
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.GetKeyVaultSyncStatusImpl
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.LeaveKeyVaultGroupImpl
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.PutKeyVaultDeviceLabelImpl
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.PutKeyVaultNetworkSettingsImpl
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.RevokeKeyVaultDeviceImpl
import com.mahdiwafy.keyvault.common.usecase.GetAppLinkState
import com.mahdiwafy.keyvault.common.usecase.GetAppLinkSyncCategories
import com.mahdiwafy.keyvault.common.usecase.GetAppLinkThisDevice
import com.mahdiwafy.keyvault.common.usecase.PutAppLinkDeviceLabel
import com.mahdiwafy.keyvault.common.usecase.PutAppLinkNetwork
import com.mahdiwafy.keyvault.common.usecase.PutAppLinkSyncCategory
import com.mahdiwafy.keyvault.provider.keyvault.P2pGroupHosts
import com.mahdiwafy.keyvault.provider.keyvault.P2pMembershipStore
import com.mahdiwafy.keyvault.provider.keyvault.applink.AppLinkSync
import com.mahdiwafy.keyvault.provider.keyvault.applink.GetAppLinkStateImpl
import com.mahdiwafy.keyvault.provider.keyvault.applink.GetAppLinkSyncCategoriesImpl
import com.mahdiwafy.keyvault.provider.keyvault.applink.GetAppLinkThisDeviceImpl
import com.mahdiwafy.keyvault.provider.keyvault.applink.PutAppLinkDeviceLabelImpl
import com.mahdiwafy.keyvault.provider.keyvault.applink.PutAppLinkNetworkImpl
import com.mahdiwafy.keyvault.provider.keyvault.applink.PutAppLinkSyncCategoryImpl
import com.mahdiwafy.keyvault.provider.keyvault.session.KeyVaultSessionLauncher
import com.mahdiwafy.keyvault.provider.keyvault.session.KeyVaultSessionRegistry
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.internal.SaveBitwardenAccount
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.internal.SaveBitwardenAccountImpl
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.internal.VerifyBitwardenLogin
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.util.ModifyCipherById
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.util.ModifyFolderById
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.util.ModifyProfileById
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.util.ModifySendById
import org.koin.dsl.bind
import org.koin.dsl.module
import org.koin.plugin.module.dsl.scoped

internal class VaultOperationsModule {
    val module = module {
        scope<VaultSessionScope> {
            scoped<VaultSettingsKeyValueStore> {
                SqlDelightVaultSettingsKeyValueStore(
                    databaseManager = get(),
                    dispatcher = databaseDispatcher(),
                )
            }

            scoped<GetHibpApiTokenImpl>() bind GetHibpApiToken::class

            scoped<PutHibpApiTokenImpl>() bind PutHibpApiToken::class

            scoped<GetNetworkProxyImpl>() bind GetNetworkProxy::class

            scoped<PutNetworkProxyImpl>() bind PutNetworkProxy::class

            scoped<CheckHibpApiTokenImpl>() bind CheckHibpApiToken::class

            scoped<GetCanAddAccountImpl>() bind GetCanAddAccount::class

            scoped<GetEnvSendUrlImpl>() bind GetEnvSendUrl::class

            scoped<GetNavItemsConfig> {
                GetNavItemsConfigImpl(
                    getAccounts = get(),
                    getProfiles = get(),
                    getCiphers = get(),
                    settingsReadRepository = get(),
                    settingsReadWriteRepository = get(),
                    windowCoroutineScope = get(),
                )
            }

            scoped<AddUrlOverrideImpl>() bind AddUrlOverride::class

            scoped<AddUrlBlockImpl>() bind AddUrlBlock::class

            scoped<GetUrlOverridesImpl> {
                GetUrlOverridesImpl(
                    urlOverrideRepository = get(),
                )
            } bind GetUrlOverrides::class

            scoped<GetUrlBlocksImpl> {
                GetUrlBlocksImpl(
                    urlBlockRepository = get(),
                )
            } bind GetUrlBlocks::class

            scoped<RemoveUrlOverrideByIdImpl>() bind RemoveUrlOverrideById::class

            scoped<RemoveUrlBlockByIdImpl>() bind RemoveUrlBlockById::class

            scoped<RemovePrivilegedAppByIdImpl>() bind RemovePrivilegedAppById::class

            scoped<GetAccountsImpl> {
                GetAccountsImpl(
                    tokenRepository = get(),
                    context = get(),
                )
            } bind GetAccounts::class

            scoped<GetSyncStatusImpl> {
                GetSyncStatusImpl(
                    permissionService = get(),
                    getAccounts = get(),
                    getProfiles = get(),
                    getMetas = get(),
                    getCiphers = get(),
                    getFolders = get(),
                    getSends = get(),
                    syncSupervisor = get(),
                    getLocalNetworkAccessHint = get(),
                    getAppUpdate = get(),
                    presence = get<NativeDevicePresence>()::presence,
                )
            } bind GetSyncStatus::class

            scoped<GetLocalNetworkAccessHint> {
                GetLocalNetworkAccessHintImpl(
                    tokenRepository = get(),
                    backupConfigRepository = get(),
                )
            }

            scoped<GetAccountsHasErrorImpl>() bind GetAccountsHasError::class

            scoped<GetAccountHasErrorImpl>() bind GetAccountHasError::class

            scoped<GetCipherSnapshots> {
                GetCipherSnapshotsImpl(
                    logRepository = get(),
                    databaseManager = get(),
                    getPasswordStrength = get(),
                    windowCoroutineScope = get(),
                    dbDispatcher = databaseDispatcher(),
                    gpgKeyMetadataResolver = get(),
                    nativeAccountSave = get(),
                )
            }

            scoped<GetCiphersImpl>() bind GetCiphers::class

            scoped<GetGpgDecryptionKeysImpl>() bind GetGpgDecryptionKeys::class

            scoped<RefreshGpgPublicKeysImpl>() bind RefreshGpgPublicKeys::class

            scoped<GpgKeyserverRefreshWorkerImpl> {
                GpgKeyserverRefreshWorkerImpl(
                    getGpgKeyserverAutoRefresh = get(),
                    getGpgKeyserverRefreshInterval = get(),
                    getGpgKeyserverLastRefresh = get(),
                    getCiphers = get(),
                    refreshGpgPublicKeys = get(),
                    logRepository = get(),
                )
            } bind GpgKeyserverRefreshWorker::class

            scoped<HistoryRetentionWorkerImpl> {
                HistoryRetentionWorkerImpl(
                    getAgentHistoryRetention = get(),
                    removeAgentHistoryOlderThan = get(),
                    getGeneratorHistoryRetention = get(),
                    removeGeneratorHistoryOlderThan = get(),
                    removeCipherUsageHistoryOlderThan = get(),
                    logRepository = get(),
                )
            } bind HistoryRetentionWorker::class

            scoped<VerifyGpgPublicKeyImpl>() bind VerifyGpgPublicKey::class
            scoped<GetGpgKeyserverStateImpl>() bind GetGpgKeyserverState::class

            scoped<GetSendsImpl> {
                GetSendsImpl(
                    logRepository = get(),
                    sendRepository = get(),
                    windowCoroutineScope = get(),
                )
            } bind GetSends::class

            scoped<GetTagsImpl>() bind GetTags::class

            scoped<GetCollectionsImpl> {
                GetCollectionsImpl(
                    logRepository = get(),
                    collectionRepository = get(),
                    windowCoroutineScope = get(),
                )
            } bind GetCollections::class

            scoped<GetOrganizationsImpl> {
                GetOrganizationsImpl(
                    logRepository = get(),
                    organizationRepository = get(),
                    windowCoroutineScope = get(),
                )
            } bind GetOrganizations::class

            scoped<GetPrivilegedAppsImpl> {
                GetPrivilegedAppsImpl(
                    appPrivilegedAppRepository = get(),
                    userPrivilegedAppRepository = get(),
                )
            } bind GetPrivilegedApps::class

            scoped<GetFingerprintImpl> {
                GetFingerprintImpl(
                    cryptoGenerator = get(),
                    wordlistService = get(),
                )
            } bind GetFingerprint::class

            scoped<GetFingerprintByAccountImpl> {
                GetFingerprintByAccountImpl(
                    profileRepository = get(),
                    base64Service = get(),
                    getFingerprint = get(),
                )
            } bind GetFingerprintByAccount::class

            scoped<BitwardenAuthRequestClient>() bind AuthRequestRemoteDataSource::class

            scoped<AuthRequestRepositoryImpl>() bind AuthRequestRepository::class

            scoped<GetAuthRequestsImpl>() bind GetAuthRequests::class

            scoped<GetAuthRequestByIdImpl>() bind GetAuthRequestById::class

            scoped<RefreshAuthRequestsImpl>() bind RefreshAuthRequests::class

            scoped<RespondToAuthRequestImpl>() bind RespondToAuthRequest::class

            scoped<GetEquivalentDomainsImpl> {
                GetEquivalentDomainsImpl(
                    logRepository = get(),
                    domainRepository = get(),
                    windowCoroutineScope = get(),
                )
            } bind GetEquivalentDomains::class

            scoped<EquivalentDomainsBuilderFactory>()

            scoped<DefaultSearchTokenizer> { DefaultSearchTokenizer() } bind SearchTokenizer::class

            scoped<Bm25SearchScorer> { Bm25SearchScorer() } bind SearchScorer::class

            scoped<DefaultSearchExecutor>() bind SearchExecutor::class

            scoped<VaultSearchTraceSink> {
                if (isRelease) {
                    NoOpVaultSearchTraceSink
                } else {
                    DevVaultSearchTraceSink(
                        logRepository = get<LogRepository>(),
                    )
                }
            }

            scoped<DefaultVaultSearchLexer>() bind VaultSearchLexer::class

            scoped<VaultSearchParser> {
                DefaultVaultSearchParser(
                    lexer = get(),
                )
            }

            scoped<GetVaultSearchQualifierCatalogImpl>() bind GetVaultSearchQualifierCatalog::class

            scoped<VaultSearchQueryCompiler> {
                DefaultVaultSearchQueryCompiler(
                    tokenizer = get(),
                )
            }

            scoped<VaultSearchQueryHighlighter> {
                DefaultVaultSearchQueryHighlighter(
                    parser = get(),
                )
            }

            scoped<VaultSearchIndexBuilder> {
                DefaultVaultSearchIndexBuilder(
                    tokenizer = get(),
                    scorer = get(),
                    executor = get(),
                    parser = get(),
                    compiler = get(),
                    traceSink = get(),
                )
            }

            scoped<GetVaultSearchIndexImpl> {
                GetVaultSearchIndexImpl(
                    logRepository = get(),
                    getCipherSnapshots = get(),
                    getAccounts = get(),
                    getFolders = get(),
                    getTags = get(),
                    getCollections = get(),
                    getOrganizations = get(),
                    searchIndexBuilder = get(),
                    windowCoroutineScope = get(),
                )
            } bind GetVaultSearchIndex::class

            scoped<GetFoldersImpl> {
                GetFoldersImpl(
                    logRepository = get(),
                    folderRepository = get(),
                    windowCoroutineScope = get(),
                )
            } bind GetFolders::class

            scoped<GetFolderTreeImpl>() bind GetFolderTree::class

            scoped<GetFolderTreeByIdImpl> {
                GetFolderTreeByIdImpl(
                    getFolders = get(),
                    getFolderTree = get(),
                )
            } bind GetFolderTreeById::class

            scoped<GetProfilesImpl> {
                GetProfilesImpl(
                    tokenRepository = get(),
                    profileRepository = get(),
                    windowCoroutineScope = get(),
                    context = get(),
                )
            } bind GetProfiles::class

            scoped<GetMetasImpl> {
                GetMetasImpl(
                    metaRepository = get(),
                    driveAvailable = get<GoogleDriveAuthService>().isAvailable,
                    failures = get<NativeSyncFailures>().byAccount,
                    windowCoroutineScope = get(),
                )
            } bind GetMetas::class

            scoped<VerifyBitwardenLogin>()
            scoped<SaveBitwardenAccountImpl>() bind SaveBitwardenAccount::class
            scoped<BitwardenSsoService>()
            scoped<AddAccountImpl>() bind AddAccount::class

            scoped<AddKeePassAccount> {
                AddKeePassAccountImpl(
                    getPurchased = get(),
                    getAccounts = get(),
                    queueSyncById = get(),
                    supervisor = get(),
                    syncById = get(),
                    windowCoroutineScope = get(),
                    logRepository = get(),
                    cryptoGenerator = get(),
                    fileService = get(),
                    base64Service = get(),
                    webDavClientFactory = get(),
                    s3ClientFactory = get(),
                    googleDriveClientFactory = get(),
                    stagingSpoolFactory = get(),
                    db = get(),
                )
            }

            scoped<AddNativeAccount> {
                AddNativeAccountImpl(
                    getPurchased = get(),
                    getAccounts = get(),
                    confirmAccessByPassword = get(),
                    db = get(),
                    factory = get(),
                    cleanup = get(),
                    markBackupAsDirty = get(),
                    clock = Clock.System,
                    getAppLinkThisDevice = get(),
                )
            }

            scoped<ImportCompanionBitwardenAccountImpl>() bind ImportCompanionBitwardenAccount::class

            scoped<ImportCompanionKeePassAccountUseCase> {
                ImportCompanionKeePassAccountImpl(
                    addKeePassAccount = get(),
                )
            }

            scoped<GetDefaultDeviceLabelImpl>() bind GetDefaultDeviceLabel::class

            scoped<P2pMembershipStore>()

            scoped<GetKeyVaultDevicesImpl>() bind GetKeyVaultDevices::class

            scoped<GetKeyVaultSyncStatusImpl>() bind GetKeyVaultSyncStatus::class

            scoped<GetKeyVaultNetworkSettingsImpl>() bind GetKeyVaultNetworkSettings::class

            scoped<PutKeyVaultNetworkSettingsImpl>() bind PutKeyVaultNetworkSettings::class

            scoped<PutKeyVaultDeviceLabel> {
                PutKeyVaultDeviceLabelImpl(
                    db = get(),
                    membershipStore = get(),
                    crypto = get(),
                    queueSync = get(),
                    windowCoroutineScope = get(),
                )
            }

            scoped<RevokeKeyVaultDevice> {
                RevokeKeyVaultDeviceImpl(
                    db = get(),
                    crypto = get(),
                    authorityKeys = get(),
                    queueSync = get(),
                    windowCoroutineScope = get(),
                )
            }

            scoped<GetAppLinkStateImpl>() bind GetAppLinkState::class

            scoped<GetAppLinkSyncCategoriesImpl>() bind GetAppLinkSyncCategories::class

            scoped<GetAppLinkThisDeviceImpl>() bind GetAppLinkThisDevice::class

            scoped<PutAppLinkDeviceLabelImpl>() bind PutAppLinkDeviceLabel::class

            scoped<PutAppLinkNetworkImpl>() bind PutAppLinkNetwork::class

            scoped<PutAppLinkSyncCategory> {
                val scope = this
                PutAppLinkSyncCategoryImpl(
                    switches = get(),
                    queueSync = { scope.get<AppLinkSync>().queueSync() },
                    sessions = { scope.get<KeyVaultSessionLauncher>() },
                )
            }

            scoped<LeaveKeyVaultGroup> {
                val registry = get<KeyVaultSessionRegistry>()
                val hosts = get<P2pGroupHosts>()
                LeaveKeyVaultGroupImpl(
                    db = get(),
                    crypto = get(),
                    authorityKeys = get(),
                    dissolve = { groupId ->
                        hosts.forGroup(groupId).dissolve(groupId)
                    },
                    retainLive = registry::retainForPublication,
                )
            }

            scoped<RotateDeviceIdUseCase>()

            scoped<ReconnectKeePassDatabase>()
            scoped<RepairKeePassAccount>()
            scoped<RemoveAccountsImpl>() bind RemoveAccounts::class

            scoped<RemoveAccountByIdImpl>() bind RemoveAccountById::class

            scoped<ModifyCipherById>()

            scoped<ModifySendById>()

            scoped<ModifyFolderById>()

            scoped<ModifyProfileById>()

            scoped<TrashCipherByIdImpl>() bind TrashCipherById::class

            scoped<ArchiveCipherByIdImpl>() bind ArchiveCipherById::class

            scoped<NativeImportWriterImpl>() bind NativeImportWriter::class

            scoped<CommitImportPlanImpl>() bind CommitImportPlan::class

            scoped<TrashCipherByFolderIdImpl>() bind TrashCipherByFolderId::class

            scoped<RestoreCipherByIdImpl>() bind RestoreCipherById::class

            scoped<UnarchiveCipherByIdImpl>() bind UnarchiveCipherById::class

            scoped<MoveCipherToFolderByIdImpl>() bind MoveCipherToFolderById::class

            scoped<RemoveCipherByIdImpl>() bind RemoveCipherById::class

            scoped<RemoveSendByIdImpl>() bind RemoveSendById::class

            scoped<PatchSendByIdImpl>() bind PatchSendById::class

            scoped<RemoveFolderByIdImpl>() bind RemoveFolderById::class

            scoped<MergeFolderByIdImpl>() bind MergeFolderById::class

            scoped<ChangeCipherPasswordByIdImpl>() bind ChangeCipherPasswordById::class

            scoped<ChangeCipherTotpByIdImpl>() bind ChangeCipherTotpById::class

            scoped<ChangeCipherNameByIdImpl>() bind ChangeCipherNameById::class

            scoped<ChangeGpgKeyExpirationById> {
                ChangeGpgKeyExpirationByIdImpl(
                    getCiphers = get(),
                    modifyCipherById = get(),
                    gpgKeyExpirationService = getOrNull()
                    ?: GpgKeyExpirationServiceUnsupported,
                )
            }

            scoped<ChangeCipherTagsByIdImpl>() bind ChangeCipherTagsById::class

            scoped<RetryCipherImpl>() bind RetryCipher::class

            scoped<CipherFieldSwitchToggleImpl>() bind CipherFieldSwitchToggle::class

            scoped<CipherUnsecureUrlAutoFixImpl>() bind CipherUnsecureUrlAutoFix::class

            scoped<CipherToolboxImpl>() bind CipherToolbox::class

            scoped<SendToolboxImpl>() bind SendToolbox::class

            scoped<CipherIncompleteCheckImpl>() bind CipherIncompleteCheck::class

            scoped<CipherSshKeyWeakCheckImpl>() bind CipherSshKeyWeakCheck::class

            scoped<CipherMergeImpl>() bind CipherMerge::class

            scoped<CipherExpiringCheckImpl>() bind CipherExpiringCheck::class

            scoped<CipherDuplicatesCheckImpl> {
                CipherDuplicatesCheckImpl(
                    cryptoGenerator = get(),
                    base64Service = get(),
                    similarityService = get(),
                    logRepository = get(),
                )
            } bind CipherDuplicatesCheck::class

            scoped<RenameFolderByIdImpl>() bind RenameFolderById::class

            scoped<RenameCollectionImpl>() bind RenameCollection::class

            scoped<AddFolderImpl>() bind AddFolder::class

            scoped<ResolveFolderHierarchyModeImpl>() bind ResolveFolderHierarchyMode::class

            scoped<PutBitwardenAccountColorByIdImpl>()

            scoped<PutKeePassAccountColorByIdImpl>() bind PutKeePassAccountColorById::class

            scoped<PutAccountColorByIdImpl>() bind PutAccountColorById::class

            scoped<PutBitwardenAccountMasterPasswordHintByIdImpl>()

            scoped<PutKeePassAccountMasterPasswordHintByIdImpl>() bind PutKeePassAccountMasterPasswordHintById::class

            scoped<PutAccountMasterPasswordHintByIdImpl>() bind PutAccountMasterPasswordHintById::class

            scoped<PutBitwardenAccountNameByIdImpl>()

            scoped<PutKeePassAccountNameByIdImpl>() bind PutKeePassAccountNameById::class

            scoped<PutAccountNameByIdImpl>() bind PutAccountNameById::class

            scoped<PutProfileHiddenImpl>() bind PutProfileHidden::class

            scoped<AddCipher> {
                AddCipherImpl(
                    modifyDatabase = get(),
                    addFolder = get(),
                    resolveFolderHierarchyMode = get(),
                    cryptoGenerator = get(),
                    getPasswordStrength = get(),
                    gpgKeyMetadataResolver = getOrNull(),
                    base64Service = get(),
                    pendingUploadCoordinator = get(),
                    nativeSave = get(),
                    nativeBlobs = get(),
                    fileService = get(),
                )
            }

            scoped<AddSendImpl>() bind AddSend::class

            scoped<GetCipherOpenedCountImpl>() bind GetCipherOpenedCount::class

            scoped<GetShouldRequestAppReviewImpl>() bind GetShouldRequestAppReview::class

            scoped<AddCipherFilterImpl>() bind AddCipherFilter::class

            scoped<GetCipherFiltersImpl>() bind GetCipherFilters::class

            scoped<RemoveCipherFilterByIdImpl>() bind RemoveCipherFilterById::class

            scoped<RenameCipherFilterImpl>() bind RenameCipherFilter::class

            scoped<AddUriCipherImpl>() bind AddUriCipher::class

            scoped<AddCredentialCipherImpl>() bind AddCredentialCipher::class

            scoped<AddPrivilegedAppImpl>() bind AddPrivilegedApp::class

            scoped<FavouriteCipherByIdImpl>() bind FavouriteCipherById::class

            scoped<RePromptCipherByIdImpl>() bind RePromptCipherById::class

            scoped<CopyCipherByIdImpl>() bind CopyCipherById::class

            scoped<MasterKey> {
                checkNotNull(getSource<VaultScopeSource>()).masterKey
            }

            scoped<WindowCoroutineScope> {
                WindowCoroutineScopeImpl(
                    scope = checkNotNull(getSource<VaultScopeSource>()).coroutineScope,
                    showMessage = get(),
                )
            }
        }
    }
}
