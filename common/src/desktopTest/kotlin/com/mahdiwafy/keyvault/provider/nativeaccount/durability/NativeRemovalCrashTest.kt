package com.mahdiwafy.keyvault.provider.nativeaccount.durability

import com.mahdiwafy.keyvault.common.io.bind
import com.mahdiwafy.keyvault.common.model.AccountId
import com.mahdiwafy.keyvault.data.Database
import com.mahdiwafy.keyvault.provider.bitwarden.sync.v2.UploadTestMarkBackupAsDirty
import com.mahdiwafy.keyvault.provider.bitwarden.sync.v2.UploadTestUnusedFileService
import com.mahdiwafy.keyvault.provider.bitwarden.sync.v2.UploadTestWatchdog
import com.mahdiwafy.keyvault.provider.bitwarden.sync.v2.createUploadTestDatabase
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.RemoveAccountByIdImpl
import com.mahdiwafy.keyvault.provider.keyvault.session.SerializedTestDatabaseManager
import com.mahdiwafy.keyvault.provider.nativeaccount.NativeAccountCleanup
import com.mahdiwafy.keyvault.provider.nativeaccount.NativeAccountRemovalTest.NoOfflineAttachments
import com.mahdiwafy.keyvault.provider.nativeaccount.NativeAccountRemovalTest.NoPendingUploads
import com.mahdiwafy.keyvault.provider.nativeaccount.keys.NoNativeHardwareKey
import com.mahdiwafy.keyvault.provider.nativeaccount.newTestNativeAccount
import com.mahdiwafy.keyvault.provider.nativeaccount.noBackups
import com.mahdiwafy.keyvault.provider.nativeaccount.sync.NativeSessions
import com.mahdiwafy.keyvault.provider.nativeaccount.testNativeBlobStore
import com.mahdiwafy.keyvault.provider.nativeaccount.testNativeCrypto
import com.mahdiwafy.keyvault.util.io.toKotlinxIoPath
import kotlinx.coroutines.runBlocking
import java.nio.file.Path
import kotlin.io.path.createDirectories
import kotlin.io.path.exists
import kotlin.io.path.readText
import kotlin.io.path.writeText
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlin.time.Clock

private fun cleanup(
    manager: SerializedTestDatabaseManager,
    root: Path,
    point: CrashPoint? = null,
) = NativeAccountCleanup(
    manager,
    UploadTestUnusedFileService,
    NoNativeHardwareKey(),
    testNativeBlobStore(manager, root, onDirectory = { point?.reached(CrashPoint.REMOVAL_COMMITTED) }),
)

internal fun removeAccount(
    database: Database,
    root: Path,
    point: CrashPoint,
) = runBlocking {
    val manager = SerializedTestDatabaseManager(database)
    val cleanup = cleanup(manager, root, point)
    if (point == CrashPoint.DIRECTORY_DELETED) {
        cleanup.finish().bind()
    } else {
        val remove = RemoveAccountByIdImpl(
            db = manager,
            fileService = UploadTestUnusedFileService,
            backups = noBackups(),
            watchdog = UploadTestWatchdog,
            markBackupAsDirty = UploadTestMarkBackupAsDirty,
            pendingUploadGarbageCollector = NoPendingUploads,
            offlineAttachmentReconciler = NoOfflineAttachments,
            nativeAccountCleanup = cleanup,
            nativeSessions = NativeSessions(manager, testNativeCrypto, Clock.System),
        )
        remove(setOf(AccountId(root.resolve("remove").readText()))).bind()
    }
}

class NativeRemovalCrashTest {
    @Test
    fun `cleanup survives a second crash after deleting the first directory`() = withCrashProcess {
        val removed = seed { newTestNativeAccount(driver = it.driver, schema = false) }
        root.resolve("remove").writeText(removed.accountId)
        val kept = open().use { driver ->
            val database = createUploadTestDatabase(driver)
            database.accountQueries.getIds().executeAsList().single { it != removed.accountId }
        }
        val targets = markers(removed.accountId)
        val controls = markers(kept)
        interrupt(CrashPoint.REMOVAL_COMMITTED)
        open().use { driver ->
            driver.checkIntegrity()
            assertEquals(listOf(kept), driver.firstColumn("SELECT accountId FROM account"))
            assertEquals(List(2) { removed.accountId }, driver.firstColumn("SELECT accountId FROM nativeCleanup"))
            assertTrue(targets.all { it.exists() })
        }
        interrupt(CrashPoint.DIRECTORY_DELETED)
        assertEquals(1, targets.count { it.exists() })
        repeat(2) { pass ->
            open().use { driver ->
                driver.checkIntegrity()
                val database = createUploadTestDatabase(driver)
                val pending = database.nativeCleanupQueries.getAll().executeAsList()
                assertEquals(if (pass == 0) 2 else 0, pending.size)
                runBlocking { cleanup(SerializedTestDatabaseManager(database), root).finish().bind() }
                assertTrue(database.nativeCleanupQueries.getAll().executeAsList().isEmpty())
                assertTrue(targets.none { it.exists() })
                controls.forEach { assertEquals(kept, it.readText()) }
                assertEquals(listOf(kept), database.accountQueries.getIds().executeAsList())
            }
        }
    }

    private fun NativeCrashProcess.markers(id: String): List<Path> = open().use { driver ->
        val manager = SerializedTestDatabaseManager(createUploadTestDatabase(driver))
        val store = testNativeBlobStore(manager, root)
        runBlocking {
            listOf(store.blobDirectory(id), store.sealingDirectory(id)).map { directory ->
                val path = Path.of(directory.path.toKotlinxIoPath().toString())
                check(path.startsWith(root))
                path.createDirectories().resolve("marker").also { it.writeText(id) }
            }
        }
    }
}
