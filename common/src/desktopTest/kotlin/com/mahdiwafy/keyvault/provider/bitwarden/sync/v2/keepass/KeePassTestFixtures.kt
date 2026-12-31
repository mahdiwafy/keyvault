package com.mahdiwafy.keyvault.provider.bitwarden.sync.v2.keepass

import app.keemobile.kotpass.constants.BasicField
import app.keemobile.kotpass.cryptography.EncryptedValue
import app.keemobile.kotpass.database.Credentials
import app.keemobile.kotpass.database.KeePassDatabase
import app.keemobile.kotpass.models.Entry
import app.keemobile.kotpass.models.EntryFields
import app.keemobile.kotpass.models.EntryValue
import app.keemobile.kotpass.models.Meta
import com.mahdiwafy.keyvault.common.service.crypto.CryptoGenerator
import com.mahdiwafy.keyvault.common.service.crypto.GpgKeyMetadataResolver
import com.mahdiwafy.keyvault.common.service.text.Base32Service
import com.mahdiwafy.keyvault.common.service.text.Base64Service
import com.mahdiwafy.keyvault.common.usecase.GetPasswordStrength
import com.mahdiwafy.keyvault.copy.Base32ServiceJvm
import com.mahdiwafy.keyvault.copy.Base64ServiceJvm
import com.mahdiwafy.keyvault.core.store.bitwarden.BitwardenCipher
import com.mahdiwafy.keyvault.core.store.bitwarden.BitwardenFolder
import com.mahdiwafy.keyvault.core.store.bitwarden.BitwardenService
import com.mahdiwafy.keyvault.core.store.bitwarden.FileLocation
import com.mahdiwafy.keyvault.core.store.bitwarden.KeePassToken
import com.mahdiwafy.keyvault.data.Database
import com.mahdiwafy.keyvault.provider.bitwarden.sync.v2.ACCOUNT_ID
import com.mahdiwafy.keyvault.provider.bitwarden.sync.v2.UploadTestCryptoGenerator
import com.mahdiwafy.keyvault.provider.bitwarden.sync.v2.UploadTestPasswordStrength
import com.mahdiwafy.keyvault.provider.bitwarden.sync.v2.UploadTestUnusedFileService
import com.mahdiwafy.keyvault.provider.bitwarden.sync.v2.keepass.codec.KeePassCipherCodec
import com.mahdiwafy.keyvault.provider.bitwarden.sync.v2.UploadTestServer
import com.mahdiwafy.keyvault.provider.bitwarden.sync.v2.UploadTestVaultDatabaseManager
import com.mahdiwafy.keyvault.provider.bitwarden.sync.v2.createUploadTestDatabase
import com.mahdiwafy.keyvault.provider.bitwarden.upload.FailingPendingUploadCoordinator
import com.mahdiwafy.keyvault.provider.bitwarden.upload.PendingUploadCoordinator
import kotlin.time.Instant
import kotlin.uuid.Uuid
import kotlinx.serialization.json.Json

internal val testBase32Service: Base32Service = Base32ServiceJvm()
internal val testBase64Service: Base64Service = Base64ServiceJvm()
internal val testCryptoGenerator = UploadTestCryptoGenerator
internal val testJson: Json = UploadTestServer.json

internal typealias TestVaultDatabaseManager = UploadTestVaultDatabaseManager

private val TEST_REVISION_DATE = Instant.parse("2024-01-01T00:00:00Z")

internal fun createTestDatabase(): Database = createUploadTestDatabase()

internal fun createTestKeePassDatabase(): KeePassDatabase =
    KeePassDatabase.Ver3x.create(
        rootName = "Root",
        meta = Meta(),
        credentials = Credentials.from(EncryptedValue.fromString("password")),
    )

internal fun createTestCipherCodec(
    cryptoGenerator: CryptoGenerator = testCryptoGenerator,
    pendingUploadCoordinator: PendingUploadCoordinator = FailingPendingUploadCoordinator,
    getPasswordStrength: GetPasswordStrength = UploadTestPasswordStrength,
    gpgKeyMetadataResolver: GpgKeyMetadataResolver? = null,
) = KeePassCipherCodec(
    cryptoGenerator = cryptoGenerator,
    base32Service = testBase32Service,
    base64Service = testBase64Service,
    fileService = UploadTestUnusedFileService,
    pendingUploadCoordinator = pendingUploadCoordinator,
    getPasswordStrength = getPasswordStrength,
    json = testJson,
    gpgKeyMetadataResolver = gpgKeyMetadataResolver,
)

internal fun insertAccount(
    db: Database,
    accountId: String = ACCOUNT_ID,
    fileName: String = "vault.kdbx",
    uri: String = "file:///$fileName",
): KeePassToken {
    val token = KeePassToken(
        id = accountId,
        key = KeePassToken.Key(
            passwordBase64 = testBase64Service.encodeToString("password"),
        ),
        database = KeePassToken.Database(
            fileName = fileName,
            location = FileLocation.Local(
                uri = uri,
                accessToken = null,
                managedByApp = false,
                displayName = fileName,
            ),
        ),
    )
    db.accountQueries.insert(accountId = accountId, data = token)
    return token
}

internal fun insertLocalCipher(
    db: Database,
    cipher: BitwardenCipher,
) {
    db.cipherQueries.insert(
        cipherId = cipher.cipherId,
        accountId = cipher.accountId,
        folderId = cipher.folderId,
        data = cipher,
        updatedAt = cipher.revisionDate,
    )
}

internal fun testBitwardenCipher(
    cipherId: String,
    name: String = "Cipher",
    accountId: String = ACCOUNT_ID,
) = BitwardenCipher(
    accountId = accountId,
    cipherId = cipherId,
    revisionDate = TEST_REVISION_DATE,
    service = BitwardenService(version = BitwardenService.VERSION),
    keyBase64 = "cipher-key",
    name = name,
    notes = "",
    favorite = false,
    reprompt = BitwardenCipher.RepromptType.None,
    type = BitwardenCipher.Type.SecureNote,
    secureNote = BitwardenCipher.SecureNote(),
)

internal fun testBitwardenFolder(
    folderId: String,
    name: String = "Folder",
    accountId: String = ACCOUNT_ID,
) = BitwardenFolder(
    accountId = accountId,
    folderId = folderId,
    revisionDate = TEST_REVISION_DATE,
    service = BitwardenService(version = BitwardenService.VERSION),
    name = name,
)

internal fun buildEntry(
    uuid: Uuid = Uuid.random(),
    title: String = "",
    username: String = "",
    password: String = "",
    url: String = "",
    notes: String = "",
    extraFields: Map<String, EntryValue> = emptyMap(),
): Entry = Entry(
    uuid = uuid,
    fields = EntryFields.createDefault() +
            linkedMapOf(
                BasicField.Title() to EntryValue.Plain(title),
                BasicField.UserName() to EntryValue.Plain(username),
                BasicField.Password() to EntryValue.Encrypted(EncryptedValue.fromString(password)),
                BasicField.Url() to EntryValue.Plain(url),
                BasicField.Notes() to EntryValue.Plain(notes),
            ) +
            extraFields,
)
