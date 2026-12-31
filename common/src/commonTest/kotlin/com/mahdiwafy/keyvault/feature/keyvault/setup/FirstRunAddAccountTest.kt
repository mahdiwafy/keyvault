package com.mahdiwafy.keyvault.feature.keyvault.setup

import com.mahdiwafy.keyvault.common.io.bind
import com.mahdiwafy.keyvault.common.io.io
import com.mahdiwafy.keyvault.common.io.ioRaise
import com.mahdiwafy.keyvault.common.model.MasterKdf
import com.mahdiwafy.keyvault.common.model.VaultState
import com.mahdiwafy.keyvault.provider.bitwarden.ServerEnv
import kotlinx.coroutines.test.runTest
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull
import kotlin.test.assertTrue

class FirstRunAddAccountTest {
    @AfterTest
    fun tearDown() {
        PendingFirstLogin.clear()
    }

    @Test
    fun submitCreatesVaultAndStashesLoginForBinding() = runTest {
        var createdWith: Pair<String, MasterKdf.Argon2id>? = null
        val addAccount = FirstRunAddAccount(
            VaultState.Create.WithPassword(
                getCreateIo = { password, kdf ->
                    createdWith = password to kdf
                    io(Unit)
                },
            ),
        )
        val env = ServerEnv(baseUrl = "https://vault.example.com")
        addAccount(null, env, null, null, "user@example.com", "master-password").bind()

        assertEquals("master-password", createdWith?.first)
        val pending = PendingFirstLogin.consume()
        assertEquals("user@example.com", pending?.email)
        assertEquals("master-password", pending?.password)
        assertEquals(env, pending?.env)
        assertTrue(pending?.autoSubmit == true)
    }

    @Test
    fun failedVaultCreationClearsStashedLogin() = runTest {
        val addAccount = FirstRunAddAccount(
            VaultState.Create.WithPassword(
                getCreateIo = { _, _ -> ioRaise(IllegalStateException("nope")) },
            ),
        )
        assertFailsWith<IllegalStateException> {
            addAccount(null, ServerEnv(), null, null, "user@example.com", "master-password").bind()
        }
        assertNull(PendingFirstLogin.consume())
    }
}
