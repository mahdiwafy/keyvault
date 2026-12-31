package com.mahdiwafy.keyvault.integration.bitwarden

import com.mahdiwafy.keyvault.provider.bitwarden.api.builder.api
import com.mahdiwafy.keyvault.provider.bitwarden.api.builder.post
import com.mahdiwafy.keyvault.provider.bitwarden.entity.request.FolderRequest
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** Drives KeyVault's own Bitwarden client against a real server. */
class KeyVaultLoginSyncE2eTest {
    @Test
    fun `keyvault logs in syncs and creates a folder`() = runE2eTest {
        val account = accounts.register()
        val cipherId = accounts.createLoginCipher(
            accessToken = accounts.login(account).accessToken,
            account = account,
            name = "Example",
            username = "alice",
            password = "hunter2",
        )

        val session = keyvaultLogin(account)
        val secrets = session.secrets
        val accessToken = session.login.accessToken
        assertTrue(accessToken.isNotBlank())
        assertContentEquals(account.masterKey, secrets.masterKey)

        val sync = keyvaultSync(session)
        assertEquals(account.email, sync.profile.email)
        val userKey = accounts.decrypt(secrets.encryptionKey + secrets.macKey, sync.profile.key)
        assertContentEquals(account.userKey, userKey)
        val cipher = sync.ciphers.orEmpty().single { it.id == cipherId }
        assertEquals("Example", accounts.decrypt(userKey, requireNotNull(cipher.name)).decodeToString())

        val folder = env.api.folders.post(
            httpClient = httpClient,
            env = env,
            token = accessToken,
            body = FolderRequest(name = accounts.encrypt(account, "KeyVault E2E")),
        )
        val syncedFolder = keyvaultSync(session)
            .folders
            .orEmpty()
            .single { it.id == folder.id }
        assertEquals("KeyVault E2E", accounts.decrypt(userKey, syncedFolder.name).decodeToString())
    }
}
