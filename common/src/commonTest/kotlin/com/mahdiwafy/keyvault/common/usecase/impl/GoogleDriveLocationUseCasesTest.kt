package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.exception.KeePassFileAlreadyExistsException
import com.mahdiwafy.keyvault.common.io.bind
import com.mahdiwafy.keyvault.common.model.GoogleDriveLocation
import com.mahdiwafy.keyvault.common.service.googledrive.GoogleDriveClientFactory
import com.mahdiwafy.keyvault.common.service.googledrive.GoogleDriveKeyVaultFiles
import com.mahdiwafy.keyvault.common.service.googledrive.InMemoryGoogleDriveClient
import com.mahdiwafy.keyvault.common.usecase.ListGoogleDriveItems
import com.mahdiwafy.keyvault.common.usecase.PrepareGoogleDriveLocation
import com.mahdiwafy.keyvault.core.store.bitwarden.OAuthAccount
import com.mahdiwafy.keyvault.core.store.bitwarden.OAuthGrant
import com.mahdiwafy.keyvault.util.googledrive.GoogleDrive
import com.mahdiwafy.keyvault.util.googledrive.GoogleDriveClient
import com.mahdiwafy.keyvault.util.googledrive.GoogleDriveFilePage
import com.mahdiwafy.keyvault.util.googledrive.GoogleDriveFileQuery
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertIs
import kotlin.test.assertTrue

class GoogleDriveLocationUseCasesTest {
    private val drive = InMemoryGoogleDriveClient()
    private val factory = GoogleDriveClientFactory { drive }
    private val account = OAuthAccount(
        providerAccountId = "p1",
        email = "user@example.com",
        grant = OAuthGrant.GooglePlayServices,
    )

    private suspend fun list(kind: ListGoogleDriveItems.Kind) =
        ListGoogleDriveItemsImpl(factory)(ListGoogleDriveItems.Request(account, kind)).bind()

    private suspend fun prepare(
        request: PrepareGoogleDriveLocation.Request,
        client: GoogleDriveClient = drive,
    ) = PrepareGoogleDriveLocationImpl(GoogleDriveClientFactory { client })(request).bind()

    private fun putDatabase(name: String, parentId: String) = drive.putFile(
        name = name,
        parentId = parentId,
        mimeType = GoogleDriveKeyVaultFiles.GoogleDrive.MIME_TYPE_FILE,
        appProperties = mapOf(GoogleDriveKeyVaultFiles.APP_PROPERTY to GoogleDriveKeyVaultFiles.APP_PROPERTY_BACKUP),
    )

    @Test
    fun `folders are the ones at the top of My Drive across pages by name`() = runTest {
        val b = drive.putFolder("b")
        drive.putFolder("blobs", parentId = b.id)
        drive.putFolder("A")
        drive.trash(drive.putFolder("trashed").id)
        drive.putFile("file", parentId = GoogleDrive.ROOT_FOLDER_ID)
        drive.putFolder("c")

        val folders = list(ListGoogleDriveItems.Kind.Folders)

        assertEquals(listOf("A", "b", "c"), folders.map { it.name })
    }

    @Test
    fun `databases are the marked files with the names of their folders`() = runTest {
        val folder = drive.putFolder("KeyVault")
        putDatabase("work.kdbx", parentId = folder.id)
        putDatabase("home.kdbx", parentId = GoogleDrive.ROOT_FOLDER_ID)
        drive.putFile("backup.zip", parentId = folder.id)

        val databases = list(ListGoogleDriveItems.Kind.Databases)

        assertEquals(listOf("home.kdbx", "work.kdbx"), databases.map { it.name })
        assertEquals(listOf(null, "KeyVault"), databases.map { it.parentName })
        assertEquals(folder.id, databases.last().parentId)
    }

    @Test
    fun `no databases need no folder listing`() = runTest {
        drive.putFolder("KeyVault")

        assertTrue(list(ListGoogleDriveItems.Kind.Databases).isEmpty())
        assertEquals(listOf("listFiles"), drive.calls)
    }

    @Test
    fun `a missing folder is created at the top of My Drive`() = runTest {
        val location = prepare(PrepareGoogleDriveLocation.Request.Folder(account, null, " KeyVault backups "))

        val folder = assertIs<GoogleDriveLocation.Folder>(location)
        assertEquals("KeyVault backups", folder.folderName)
        val created = drive.files.single()
        assertEquals(created.id, folder.folderId)
        assertEquals(listOf(GoogleDrive.ROOT_FOLDER_ID), created.parents)
        assertTrue(created.isFolder)
    }

    @Test
    fun `an existing folder is found by its name oldest first`() = runTest {
        val oldest = drive.putFolder("KeyVault backups")
        drive.putFolder("KeyVault backups")
        drive.putFolder("KeyVault backups", parentId = oldest.id)
        // Drive lists files in no promised order.
        val newestFirst = object : GoogleDriveClient by drive {
            override suspend fun listFiles(
                query: GoogleDriveFileQuery,
                pageToken: String?,
                pageSize: Int?,
            ): GoogleDriveFilePage = drive.listFiles(query, pageToken, pageSize)
                .let { page -> page.copy(files = page.files.asReversed()) }
        }

        val location = prepare(
            request = PrepareGoogleDriveLocation.Request.Folder(account, null, "KeyVault backups"),
            client = newestFirst,
        )

        assertEquals(oldest.id, assertIs<GoogleDriveLocation.Folder>(location).folderId)
        assertTrue("createFolder" !in drive.calls)
    }

    @Test
    fun `a picked folder wins over others of the name unless it is gone`() = runTest {
        drive.putFolder("KeyVault backups")
        val picked = drive.putFolder("KeyVault backups")

        val location = prepare(PrepareGoogleDriveLocation.Request.Folder(account, picked.id, "KeyVault backups"))
        assertEquals(picked.id, assertIs<GoogleDriveLocation.Folder>(location).folderId)

        drive.trash(picked.id)
        val fallback = prepare(PrepareGoogleDriveLocation.Request.Folder(account, picked.id, "KeyVault backups"))
        assertTrue(assertIs<GoogleDriveLocation.Folder>(fallback).folderId != picked.id)
    }

    @Test
    fun `a new database reserves its file`() = runTest {
        val request = PrepareGoogleDriveLocation.Request.NewDatabase(account, null, "KeyVault", " vault.kdbx ")

        val file = assertIs<GoogleDriveLocation.File>(prepare(request))

        val folder = drive.files.single()
        assertEquals("vault.kdbx", file.fileName)
        assertEquals(folder.id, file.parentId)
        assertEquals("KeyVault/vault.kdbx", file.pathHint)
        // The ID is reserved; the first save creates the file.
        assertTrue(drive.files.none { it.id == file.fileId })
        assertTrue("generateFileIds" in drive.calls)
    }

    @Test
    fun `a new database may not take the name of a file in the folder`() = runTest {
        val folder = drive.putFolder("KeyVault")
        drive.putFile("vault.kdbx", parentId = folder.id)
        val request = PrepareGoogleDriveLocation.Request.NewDatabase(account, folder.id, "KeyVault", "vault.kdbx")

        assertFailsWith<KeePassFileAlreadyExistsException> { prepare(request) }
        assertTrue("generateFileIds" !in drive.calls)
    }
}
