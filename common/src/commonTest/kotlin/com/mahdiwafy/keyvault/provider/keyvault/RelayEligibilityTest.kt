package com.mahdiwafy.keyvault.provider.keyvault

import com.mahdiwafy.keyvault.common.model.Premium
import com.mahdiwafy.keyvault.provider.keyvault.transport.KeyVaultRelayDefaults
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class RelayEligibilityTest {
    @Test
    fun `only a purchase enables the hosted relay`() {
        val hosted = listOf(
            null,
            "",
            "  ",
            KeyVaultRelayDefaults.RELAY_URL,
            "https://relay.keyvault.mahdiwafy.my.id/v1/ws/",
            "wss://RELAY.KEYVAULT.DEV./",
            " wss://relay.keyvault.mahdiwafy.my.id:443 ",
            "wss://relay.keyvault.mahdiwafy.my.id:8443/another/path",
            "ws://relay.keyvault.mahdiwafy.my.id",
            "wss://relay。keyvault.mahdiwafy.my.id",
            "wss://ｒelay.keyvault.mahdiwafy.my.id",
            "wss://relay%2Ekeyvault.mahdiwafy.my.id",
            "wss://relay%E3%80%82keyvault.mahdiwafy.my.id",
            "wss://relay%EF%BC%8Ekeyvault.mahdiwafy.my.id",
            "wss://%EF%BD%92elay.keyvault.mahdiwafy.my.id",
            "wss://relay.keyvault.mahdiwafy.my.id%E3%80%82",
        )
        Premium.entries.forEach { premium ->
            hosted.forEach { relay ->
                assertEquals(
                    premium == Premium.PURCHASED,
                    canPairThroughRelay(premium, relay),
                    "$premium, $relay",
                )
            }
        }
    }

    @Test
    fun `every status can use a self-hosted relay`() {
        val custom = listOf(
            "wss://relay.example.com",
            "wss://münchen.example.com",
            "wss://m%C3%BCnchen.example.com",
            " https://Relay.Example.com:8443/custom/v1/ws/ ",
            "ws://127.0.0.1:7400",
            "http://localhost:7400",
            "wss://[::1]:7400",
        )
        Premium.entries.forEach { premium ->
            custom.forEach { relay ->
                assertTrue(canPairThroughRelay(premium, relay), "$premium, $relay")
            }
        }
    }

    @Test
    fun `invalid relay URLs do not grant eligibility`() {
        val invalid = listOf(
            "relay.example.com",
            "ftp://relay.example.com",
            "wss://",
            "wss:///missing-host",
            "wss://:443",
            "wss://relay example.com",
            "wss://relay.example.com:not-a-port",
            "wss://relay.keyvault.mahdiwafy.my.id%20",
            "wss://relay.keyvault.mahdiwafy.my.id%00",
            "wss://relay.keyvault.mahdiwafy.my.id%2f",
            "wss://relay.keyvault.mahdiwafy.my.id%3A443",
            "wss://relay%252Ekeyvault.mahdiwafy.my.id",
        )
        invalid.forEach { relay -> assertNull(relayHostOrNull(relay), relay) }
        listOf(Premium.NONE, Premium.INCLUDED).forEach { premium ->
            invalid.forEach { relay ->
                assertFalse(canPairThroughRelay(premium, relay), "$premium, $relay")
            }
        }
    }
}
