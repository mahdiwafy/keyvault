package com.mahdiwafy.keyvault.feature.home.vault.add

import com.mahdiwafy.keyvault.common.model.getOrNull
import com.mahdiwafy.keyvault.common.service.crypto.GpgKeyEditorImportReconciler
import com.mahdiwafy.keyvault.common.service.crypto.GpgKeyExpirationService
import com.mahdiwafy.keyvault.common.service.crypto.GpgKeyExpirationServiceUnsupported
import com.mahdiwafy.keyvault.common.service.crypto.GpgKeyImportService
import com.mahdiwafy.keyvault.common.service.crypto.GpgKeyImportServiceUnsupported
import com.mahdiwafy.keyvault.common.service.crypto.GpgPublicKeyParser
import com.mahdiwafy.keyvault.common.service.crypto.GpgPublicKeyParserUnsupported
import com.mahdiwafy.keyvault.common.service.crypto.GpgUserIdReplacementService
import com.mahdiwafy.keyvault.common.service.crypto.GpgUserIdReplacementServiceUnsupported
import com.mahdiwafy.keyvault.common.service.crypto.GpgUserIdRevocationService
import com.mahdiwafy.keyvault.common.service.crypto.GpgUserIdRevocationServiceUnsupported
import com.mahdiwafy.keyvault.common.service.crypto.GpgUserIdUpdateService
import com.mahdiwafy.keyvault.common.service.crypto.GpgUserIdUpdateServiceUnsupported
import com.mahdiwafy.keyvault.common.service.crypto.SshCertificateParser
import com.mahdiwafy.keyvault.common.service.crypto.SshKeyImportService
import com.mahdiwafy.keyvault.common.service.database.vault.VaultDatabaseManager
import com.mahdiwafy.keyvault.common.service.editor.EditorDraftStore
import com.mahdiwafy.keyvault.common.service.file.FileService
import com.mahdiwafy.keyvault.common.service.googleauthenticator.OtpMigrationService
import com.mahdiwafy.keyvault.common.service.text.TextService
import com.mahdiwafy.keyvault.common.usecase.AddCipher
import com.mahdiwafy.keyvault.common.usecase.CipherMerge
import com.mahdiwafy.keyvault.common.usecase.CipherUnsecureUrlCheck
import com.mahdiwafy.keyvault.common.usecase.DateFormatter
import com.mahdiwafy.keyvault.common.usecase.GetAccounts
import com.mahdiwafy.keyvault.common.usecase.GetAppIcons
import com.mahdiwafy.keyvault.common.usecase.GetAutofillDefaultMatchDetection
import com.mahdiwafy.keyvault.common.usecase.GetCanWrite
import com.mahdiwafy.keyvault.common.usecase.GetCiphers
import com.mahdiwafy.keyvault.common.usecase.GetCollections
import com.mahdiwafy.keyvault.common.usecase.GetFolders
import com.mahdiwafy.keyvault.common.usecase.GetGravatarUrl
import com.mahdiwafy.keyvault.common.usecase.GetMarkdown
import com.mahdiwafy.keyvault.common.usecase.GetOrganizations
import com.mahdiwafy.keyvault.common.usecase.GetProfiles
import com.mahdiwafy.keyvault.common.usecase.GetWebsiteIcons
import com.mahdiwafy.keyvault.common.usecase.ShowMessage
import com.mahdiwafy.keyvault.feature.confirmation.ConfirmationRouteFactory
import com.mahdiwafy.keyvault.feature.confirmation.organization.FolderInfo
import com.mahdiwafy.keyvault.feature.editor.OwnershipState
import com.mahdiwafy.keyvault.platform.parcelize.LeParcelable
import com.mahdiwafy.keyvault.platform.parcelize.LeParcelize

internal const val SHARING_STOP_TIMEOUT_MS = 5_000L

// Android restores the original Parcelable class by name from saved screen state.
typealias VaultOwnershipData = AddItemOwnershipData

@kotlinx.serialization.Serializable
@LeParcelize
data class AddItemOwnershipData(
    override val accountId: String?,
    val folder: FolderInfo,
    val organizationId: String?,
    val collectionIds: Set<String>,
) : LeParcelable,
    OwnershipState

class VaultEditorDependencies(
    val drafts: EditorDraftStore,
    val getAccounts: GetAccounts,
    val getProfiles: GetProfiles,
    val getOrganizations: GetOrganizations,
    val getCollections: GetCollections,
    val getCanWrite: GetCanWrite,
    val getFolders: GetFolders,
    val getCiphers: GetCiphers,
    val iconVault: VaultDatabaseManager,
    val cipherMerge: CipherMerge,
    val getAppIcons: GetAppIcons,
    val getWebsiteIcons: GetWebsiteIcons,
    val getGravatarUrl: GetGravatarUrl,
    val getMarkdown: GetMarkdown,
    val textService: TextService,
    val fileService: FileService,
    val dateFormatter: DateFormatter,
    val sshKeyImportService: SshKeyImportService,
    val sshCertificateParser: SshCertificateParser,
    val gpgKeyImportService: GpgKeyImportService,
    val gpgKeyEditorImportReconciler: GpgKeyEditorImportReconciler,
    val gpgPublicKeyParser: GpgPublicKeyParser,
    val gpgKeyExpirationService: GpgKeyExpirationService,
    val gpgUserIdReplacementService: GpgUserIdReplacementService,
    val gpgUserIdUpdateService: GpgUserIdUpdateService,
    val gpgUserIdRevocationService: GpgUserIdRevocationService,
    val otpMigrationService: OtpMigrationService,
    val getAutofillDefaultMatchDetection: GetAutofillDefaultMatchDetection,
    val cipherUnsecureUrlCheck: CipherUnsecureUrlCheck,
    val showMessage: ShowMessage,
    val addCipher: AddCipher,
    val confirmationRouteFactory: ConfirmationRouteFactory,
)

fun org.koin.core.scope.Scope.vaultEditorDependencies() = VaultEditorDependencies(
    drafts = get(),
    getAccounts = get(),
    getProfiles = get(),
    getOrganizations = get(),
    getCollections = get(),
    getCanWrite = get(),
    getFolders = get(),
    getCiphers = get(),
    iconVault = get(),
    cipherMerge = get(),
    getAppIcons = get(),
    getWebsiteIcons = get(),
    getGravatarUrl = get(),
    getMarkdown = get(),
    textService = get(),
    fileService = get(),
    dateFormatter = get(),
    sshKeyImportService = get(),
    sshCertificateParser = get(),
    gpgKeyImportService = getOrNull() ?: GpgKeyImportServiceUnsupported,
    gpgKeyEditorImportReconciler = get(),
    gpgPublicKeyParser = getOrNull() ?: GpgPublicKeyParserUnsupported,
    gpgKeyExpirationService = getOrNull() ?: GpgKeyExpirationServiceUnsupported,
    gpgUserIdReplacementService = getOrNull() ?: GpgUserIdReplacementServiceUnsupported,
    gpgUserIdUpdateService = getOrNull() ?: GpgUserIdUpdateServiceUnsupported,
    gpgUserIdRevocationService = getOrNull() ?: GpgUserIdRevocationServiceUnsupported,
    otpMigrationService = get(),
    getAutofillDefaultMatchDetection = get(),
    cipherUnsecureUrlCheck = get(),
    showMessage = get(),
    addCipher = get(),
    confirmationRouteFactory = get(),
)
