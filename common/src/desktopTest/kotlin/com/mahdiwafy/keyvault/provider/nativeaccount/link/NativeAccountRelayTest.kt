package com.mahdiwafy.keyvault.provider.nativeaccount.link

import com.mahdiwafy.keyvault.common.service.serialization.createApplicationJson
import com.mahdiwafy.keyvault.core.store.bitwarden.NativeAccountToken
import com.mahdiwafy.keyvault.core.store.bitwarden.ServiceToken
import com.mahdiwafy.keyvault.provider.keyvault.transport.KeyVaultRelayDefaults
import com.mahdiwafy.keyvault.provider.nativeaccount.newTestNativeAccount
import kotlinx.serialization.encodeToString
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNotNull
import kotlin.test.assertNull

/** The relay of a native account, as its token keeps it. */
class NativeAccountRelayTest {
    private val json = createApplicationJson()

    @Test
    fun `a token written before the relay was kept reads as the relay KeyVault hosts`() {
        val token = newTestNativeAccount().token
        val old = json.encodeToString<ServiceToken>(token)
            .replace(",\"relayUrl\":null", "")
            .replace(",\"iceUrl\":null", "")
        val read = assertIs<NativeAccountToken>(json.decodeFromString<ServiceToken>(old))
        assertNull(read.relayUrl)
        assertNull(read.iceUrl)
        val endpoint = assertNotNull(read.relayEndpoint())
        assertEquals(KeyVaultRelayDefaults.endpoint(relayUrl = null, iceUrl = null).webSocketUrl, endpoint.webSocketUrl)
        assertEquals(KeyVaultRelayDefaults.ICE_URL, endpoint.iceServersUrl)
    }

    @Test
    fun `a token keeps the relay and the ICE servers it names, and one that does not read has no link`() {
        val token = newTestNativeAccount().token.copy(
            relayUrl = "wss://relay.example.com",
            iceUrl = "https://ice.example.com/v1/ice-servers",
        )
        val encoded = json.encodeToString<ServiceToken>(token)
        val read = assertIs<NativeAccountToken>(json.decodeFromString<ServiceToken>(encoded))
        assertEquals(token, read)
        val endpoint = assertNotNull(read.relayEndpoint())
        val named = KeyVaultRelayDefaults.endpoint(relayUrl = "wss://relay.example.com", iceUrl = null)
        assertEquals(named.webSocketUrl, endpoint.webSocketUrl)
        assertEquals("https://ice.example.com/v1/ice-servers", endpoint.iceServersUrl)

        assertNull(token.copy(relayUrl = "not a url").relayEndpoint())
    }
}
