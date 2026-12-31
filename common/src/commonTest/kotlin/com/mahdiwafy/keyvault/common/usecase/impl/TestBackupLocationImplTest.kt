package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.io.bind
import com.mahdiwafy.keyvault.common.service.backup.BackupByteRange
import com.mahdiwafy.keyvault.common.service.backup.BackupConfig
import com.mahdiwafy.keyvault.common.service.backup.BackupListCursor
import com.mahdiwafy.keyvault.common.service.backup.BackupObjectInfo
import com.mahdiwafy.keyvault.common.service.backup.BackupObjectKey
import com.mahdiwafy.keyvault.common.service.backup.BackupObjectKeyPrefix
import com.mahdiwafy.keyvault.common.service.backup.BackupObjectListPage
import com.mahdiwafy.keyvault.common.service.backup.BackupObjectStore
import com.mahdiwafy.keyvault.common.service.backup.BackupObjectStoreCapabilities
import com.mahdiwafy.keyvault.common.service.backup.BackupObjectStoreFactory
import com.mahdiwafy.keyvault.common.service.backup.BackupObjectStoreTestResult
import com.mahdiwafy.keyvault.common.service.backup.BackupStoreConfig
import com.mahdiwafy.keyvault.common.service.backup.BackupWriteMode
import com.mahdiwafy.keyvault.common.model.Password
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.coroutines.test.runTest
import kotlinx.io.Sink
import kotlinx.io.Source

class TestBackupLocationImplTest {
    @Test
    fun `tests selected repository path through object store factory`() = runTest {
        val factory = FakeBackupObjectStoreFactory()
        val useCase = TestBackupLocationImpl(factory)
        val config = BackupConfig(
            enabled = true,
            store = BackupStoreConfig.WebDav(
                url = "https://example.com/dav/",
                username = "alice",
                password = Password("secret"),
            ),
        )

        val result = useCase(config).bind()

        assertEquals(config.store, factory.openedStore)
        assertEquals(factory.store.result, result)
        assertEquals(1, factory.store.closeCalls)
    }
}

private class FakeBackupObjectStoreFactory : BackupObjectStoreFactory {
    val store = FakeBackupObjectStore()
    var openedStore: BackupStoreConfig? = null

    override suspend fun open(
        store: BackupStoreConfig,
    ): BackupObjectStore {
        openedStore = store
        return this.store
    }
}

private class FakeBackupObjectStore : BackupObjectStore {
    override val capabilities: BackupObjectStoreCapabilities = BackupObjectStoreCapabilities(
        atomicWholeObjectWrite = true,
        atomicReplace = true,
        rangeRead = true,
        strongReadAfterWrite = true,
        strongListAfterWrite = true,
    )
    val result = BackupObjectStoreTestResult(
        probeKey = BackupObjectKey("health-check/test.probe"),
        bytesWritten = 1L,
        bytesRead = 1L,
        listed = true,
        deleted = true,
        rangeRead = true,
        capabilities = capabilities,
    )
    var closeCalls: Int = 0

    override suspend fun test(): BackupObjectStoreTestResult = result

    override suspend fun close() {
        closeCalls += 1
    }

    override suspend fun stat(
        key: BackupObjectKey,
    ): BackupObjectInfo? = error("Not used by this test.")

    override suspend fun read(
        key: BackupObjectKey,
        range: BackupByteRange?,
    ): Source = error("Not used by this test.")

    override suspend fun write(
        key: BackupObjectKey,
        mode: BackupWriteMode,
        write: suspend (Sink) -> Unit,
    ): BackupObjectInfo = error("Not used by this test.")

    override suspend fun list(
        prefix: BackupObjectKeyPrefix,
        cursor: BackupListCursor?,
    ): BackupObjectListPage = error("Not used by this test.")

    override suspend fun delete(
        key: BackupObjectKey,
    ) {
        error("Not used by this test.")
    }
}
