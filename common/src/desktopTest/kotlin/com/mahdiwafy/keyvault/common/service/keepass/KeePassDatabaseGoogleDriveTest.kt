package com.mahdiwafy.keyvault.common.service.keepass

import com.mahdiwafy.keyvault.common.exception.GoogleDriveFileTrashedException
import com.mahdiwafy.keyvault.common.exception.KeePassDatabaseModifiedExternallyException
import com.mahdiwafy.keyvault.common.exception.KeePassFileAlreadyExistsException
import com.mahdiwafy.keyvault.common.model.GoogleDriveLocation
import com.mahdiwafy.keyvault.common.model.toFileLocation
import com.mahdiwafy.keyvault.common.service.file.FileServiceImpl
import com.mahdiwafy.keyvault.common.service.googledrive.GoogleDriveClientFactory
import com.mahdiwafy.keyvault.common.service.googledrive.GoogleDriveKeyVaultFiles
import com.mahdiwafy.keyvault.common.service.googledrive.InMemoryGoogleDriveClient
import com.mahdiwafy.keyvault.common.service.keepass.storage.KeePassDatabaseMetadata
import com.mahdiwafy.keyvault.copy.Base64ServiceJvm
import com.mahdiwafy.keyvault.core.store.bitwarden.KeePassToken
import com.mahdiwafy.keyvault.core.store.bitwarden.OAuthAccount
import com.mahdiwafy.keyvault.core.store.bitwarden.OAuthGrant
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.internal.AddKeePassAccountParams
import com.mahdiwafy.keyvault.util.googledrive.GoogleDriveNewFile
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNotEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class KeePassDatabaseGoogleDriveTest {
    private val fileService = FileServiceImpl()
    private val base64Service = Base64ServiceJvm()
    private val drive = InMemoryGoogleDriveClient()
    private val factory = GoogleDriveClientFactory { drive }

    private suspend fun location(): GoogleDriveLocation.File {
        val folder = drive.putFolder("KeyVault")
        return GoogleDriveLocation.File(
            account = OAuthAccount(
                providerAccountId = "p1",
                email = "user@example.com",
                grant = OAuthGrant.GooglePlayServices,
            ),
            fileId = drive.generateFileIds(count = 1).single(),
            fileName = "vault.kdbx",
            parentId = folder.id,
            pathHint = "KeyVault/vault.kdbx",
        )
    }

    /** The location of a database that is already in Google Drive. */
    private suspend fun existingLocation(): GoogleDriveLocation.File {
        val location = location()
        val file = drive.putFile(
            name = location.fileName,
            parentId = location.parentId!!,
            content = encodeCheapKeePassDatabase("secret"),
        )
        return location.copy(fileId = file.id)
    }

    private suspend fun create(location: GoogleDriveLocation.File) = prepareKeePassDatabase(
        fileService = fileService,
        params = params(location, AddKeePassAccountParams.Mode.New(allowOverwrite = false)),
        googleDriveClientFactory = factory,
    )

    @Test
    fun `a new database is created with its reserved ID and opens from the token`() = runTest {
        val location = location()

        create(location)
        val database = openKeePassDatabase(
            token = token(location),
            fileService = fileService,
            base64Service = base64Service,
            googleDriveClientFactory = factory,
        )

        assertEquals("KeyVault database", database.content.meta.name)
        val file = drive.files.single { it.id == location.fileId }
        assertEquals("vault.kdbx", file.name)
        assertEquals(listOf(location.parentId), file.parents)
        assertEquals(GoogleDriveKeyVaultFiles.MIME_TYPE_KEEPASS, file.mimeType)
        val mark = file.appProperties[GoogleDriveKeyVaultFiles.APP_PROPERTY]
        assertEquals(GoogleDriveKeyVaultFiles.APP_PROPERTY_KEEPASS, mark)
    }

    @Test
    fun `a new database refuses a file that exists`() = runTest {
        val location = location()
        drive.createFile(
            file = GoogleDriveNewFile(id = location.fileId, name = "vault.kdbx", parentId = location.parentId!!),
            contentLength = 0,
        ) { }

        assertFailsWith<KeePassFileAlreadyExistsException> { create(location) }
    }

    @Test
    fun `a save replaces the file only while the entity tag matches`() = runTest {
        val location = existingLocation()
        val token = token(location)
        val database = openKeePassDatabase(token, fileService, base64Service, googleDriveClientFactory = factory)
        val metadata = assertNotNull(getKeePassDatabaseMetadata(fileService, token, googleDriveClientFactory = factory))

        suspend fun save(expected: KeePassDatabaseMetadata?) =
            saveKeePassDatabase(
                fileService = fileService,
                token = token,
                database = database,
                base64Service = base64Service,
                googleDriveClientFactory = factory,
                expectedMetadata = expected,
            )

        val saved = assertNotNull(save(metadata))
        assertNotEquals(metadata.etag, saved.etag)
        assertTrue("updateFileContentIfMatch" in drive.calls)
        // Another device saved in between.
        assertFailsWith<KeePassDatabaseModifiedExternallyException> { save(metadata) }
        // A rename in Drive changes the entity tag as well.
        drive.touch(location.fileId)
        assertFailsWith<KeePassDatabaseModifiedExternallyException> { save(saved) }
    }

    @Test
    fun `a save without an expected version replaces the content`() = runTest {
        val location = existingLocation()
        val token = token(location)
        val database = openKeePassDatabase(token, fileService, base64Service, googleDriveClientFactory = factory)
        val before = assertNotNull(getKeePassDatabaseMetadata(fileService, token, googleDriveClientFactory = factory))

        val saved = saveKeePassDatabase(
            fileService = fileService,
            token = token,
            database = database,
            base64Service = base64Service,
            googleDriveClientFactory = factory,
        )

        assertNotEquals(before.etag, assertNotNull(saved).etag)
        assertTrue("updateFileContent" in drive.calls)
    }

    @Test
    fun `a database in the trash is a readable error`() = runTest {
        val location = existingLocation()
        drive.trash(location.fileId)
        val token = token(location)

        assertFailsWith<GoogleDriveFileTrashedException> {
            getKeePassDatabaseMetadata(fileService, token, googleDriveClientFactory = factory)
        }
        assertFailsWith<GoogleDriveFileTrashedException> {
            openKeePassDatabase(token, fileService, base64Service, googleDriveClientFactory = factory)
        }
    }

    private fun params(
        location: GoogleDriveLocation.File,
        mode: AddKeePassAccountParams.Mode,
    ) = AddKeePassAccountParams(
        mode = mode,
        dbUri = "KeyVault/vault.kdbx",
        dbFileName = "vault.kdbx",
        googleDrive = location,
        keyUri = null,
        password = "secret",
    )

    private fun token(
        location: GoogleDriveLocation.File,
    ) = KeePassToken(
        id = "account-id",
        key = KeePassToken.Key(
            passwordBase64 = base64Service.encodeToString("secret"),
            keyBase64 = null,
        ),
        database = KeePassToken.Database(
            fileName = "vault.kdbx",
            location = location.toFileLocation(displayName = "vault.kdbx"),
        ),
    )
}
