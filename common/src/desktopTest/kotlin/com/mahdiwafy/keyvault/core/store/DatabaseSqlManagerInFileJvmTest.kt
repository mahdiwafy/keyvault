package com.mahdiwafy.keyvault.core.store

import app.cash.sqldelight.db.QueryResult
import com.mahdiwafy.keyvault.common.io.bind
import com.mahdiwafy.keyvault.common.io.io
import com.mahdiwafy.keyvault.common.model.MasterKdfVersion
import com.mahdiwafy.keyvault.common.model.MasterKey
import com.mahdiwafy.keyvault.dataexposed.DatabaseExposed
import com.mahdiwafy.keyvault.keyvault.test.withTempDirectory
import kotlinx.coroutines.runBlocking
import kotlin.test.Test
import kotlin.test.assertEquals

class DatabaseSqlManagerInFileJvmTest {
    @Test
    fun `a query waits a minute for a long write`() = withTempDirectory("sql-manager") { directory ->
        val manager = DatabaseSqlManagerInFileJvm<Unit>(io(directory.resolve("database.sqlite").toFile()))
        val helper = runBlocking {
            manager.create(
                masterKey = MasterKey(MasterKdfVersion.V1, ByteArray(32) { it.toByte() }),
                databaseFactory = {},
                databaseSchema = DatabaseExposed.Schema,
            ).bind()
        }
        helper.driver.use { driver ->
            val timeout = driver.executeQuery(
                identifier = null,
                sql = "PRAGMA busy_timeout",
                mapper = { cursor -> QueryResult.Value(if (cursor.next().value) cursor.getLong(0) else null) },
                parameters = 0,
            ).value
            assertEquals(60_000L, timeout)
        }
    }
}
