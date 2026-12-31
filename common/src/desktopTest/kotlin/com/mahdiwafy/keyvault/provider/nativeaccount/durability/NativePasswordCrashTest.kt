package com.mahdiwafy.keyvault.provider.nativeaccount.durability

import com.mahdiwafy.keyvault.common.exception.PasswordMismatchException
import com.mahdiwafy.keyvault.common.io.bind
import com.mahdiwafy.keyvault.core.store.bitwarden.NativeAccountToken
import com.mahdiwafy.keyvault.feature.nativeaccount.model.AccountType
import com.mahdiwafy.keyvault.provider.bitwarden.sync.v2.createUploadTestDatabase
import com.mahdiwafy.keyvault.provider.keyvault.session.SerializedTestDatabaseManager
import com.mahdiwafy.keyvault.provider.nativeaccount.host.NativeHostAnswer
import com.mahdiwafy.keyvault.provider.nativeaccount.host.NativeHostStatements
import com.mahdiwafy.keyvault.provider.nativeaccount.keys.NativeKeyWrapping
import com.mahdiwafy.keyvault.provider.nativeaccount.keys.NativeKitShowAnswer
import com.mahdiwafy.keyvault.provider.nativeaccount.keys.NativeWaitingKit
import com.mahdiwafy.keyvault.provider.nativeaccount.keys.NoNativeHardwareKey
import com.mahdiwafy.keyvault.provider.nativeaccount.newTestNativeAccount
import com.mahdiwafy.keyvault.provider.nativeaccount.sync.NativeSessions
import com.mahdiwafy.keyvault.provider.nativeaccount.testNativeBlobStore
import com.mahdiwafy.keyvault.provider.nativeaccount.testNativeCrypto
import kotlinx.coroutines.runBlocking
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertIs
import kotlin.test.assertTrue
import kotlin.time.Clock

class NativePasswordCrashTest {
    private val wrapping = NativeKeyWrapping(NoNativeHardwareKey())

    @Test
    fun `interrupted staging leaves both accounts on the old password`() =
        exercise(CrashPoint.STAGING_SECOND_ACCOUNT, "old", pending = 0)

    @Test
    fun `staged accounts recover with the old fingerprint`() =
        exercise(CrashPoint.BEFORE_FINGERPRINT, "old", pending = 2)

    @Test
    fun `a durable fingerprint selects both new wraps`() = exercise(CrashPoint.AFTER_FINGERPRINT, "new", pending = 2)

    @Test
    fun `interrupted cleanup recovers both accounts on next open`() =
        exercise(CrashPoint.CLEANING_SECOND_ACCOUNT, "new", pending = 2)

    @Test
    fun `a write that commits but reports failure resolves both accounts`() =
        exercise(CrashPoint.FINGERPRINT_WRITE_REPORTED_FAILURE, "new", pending = 0)

    private fun exercise(
        point: CrashPoint,
        password: String,
        pending: Int,
    ) = withCrashProcess {
        val ids = open().use { driver ->
            runBlocking {
                PasswordProfile(root).initialize()
                val accounts = List(2) {
                    newTestNativeAccount(
                        password = "old",
                        driver = driver,
                        schema = false,
                        type = AccountType.Shareable,
                    )
                }
                val manager = SerializedTestDatabaseManager(accounts.first().database)
                assertTrue(kit(manager).done(accounts.last().accountId, saved = true))
                accounts.map { it.accountId }
            }
        }
        interrupt(point)
        val rejected = if (password == "old") "new" else "old"
        repeat(2) { pass ->
            runBlocking {
                val profile = PasswordProfile(root)
                assertFailsWith<PasswordMismatchException> { profile.unlock(rejected) }
                open(key = profile.unlock(password)).use { driver ->
                    driver.checkIntegrity()
                    val database = createUploadTestDatabase(driver)
                    val manager = SerializedTestDatabaseManager(database)
                    fun tokens() = database.accountQueries.get().executeAsList().map { it.data_ as NativeAccountToken }
                    assertEquals(ids.toSet(), tokens().map { it.id }.toSet())
                    assertEquals(if (pass == 0) pending else 0, tokens().count { it.pendingRewrap != null })
                    profile.recover(manager)
                    assertTrue(tokens().none { it.pendingRewrap != null })
                    val shown = assertIs<NativeKitShowAnswer.Shown>(kit(manager).show(ids.first(), password))
                    shown.paper.fill(' ')
                    assertEquals(NativeKitShowAnswer.NoneWaits, kit(manager).show(ids.last(), password))
                    if (pass == 0) {
                        signOnBoth(manager, ids, password, rejected)
                    } else {
                        assertEquals(ids.toSet(), driver.firstColumn("SELECT accountId FROM collection").toSet())
                    }
                }
            }
        }
    }

    private fun kit(manager: SerializedTestDatabaseManager) =
        NativeWaitingKit(manager, testNativeCrypto, wrapping, Clock.System)

    private suspend fun NativeCrashProcess.signOnBoth(
        manager: SerializedTestDatabaseManager,
        ids: List<String>,
        password: String,
        rejected: String,
    ) {
        val host = NativeHostStatements(
            manager,
            testNativeCrypto,
            wrapping,
            Clock.System,
            testNativeBlobStore(manager, root),
            NativeSessions(manager, testNativeCrypto, Clock.System),
        )
        for (id in ids) {
            assertEquals(NativeHostAnswer.WrongPassword, host.createCollection(id, "Denied", rejected).bind())
            assertIs<NativeHostAnswer.Signed>(host.createCollection(id, "After restart", password).bind())
        }
    }
}
