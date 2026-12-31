package com.mahdiwafy.keyvault.feature.home.vault.screen

import kotlin.test.Test
import kotlin.test.assertEquals

class VaultListWriteActionPolicyTest {
    @Test
    fun `unknown write capability hides actions`() {
        assertEquals(
            VaultListWriteActionPolicy.Hide,
            vaultListWriteActionPolicy(
                capability = WriteCapability.Unknown,
                selectionActive = false,
            ),
        )
    }

    @Test
    fun `authoritative write capability chooses enabled or hidden actions`() {
        assertEquals(
            VaultListWriteActionPolicy.Allow,
            vaultListWriteActionPolicy(
                capability = WriteCapability.Allowed,
                selectionActive = false,
            ),
        )
        assertEquals(
            VaultListWriteActionPolicy.Hide,
            vaultListWriteActionPolicy(
                capability = WriteCapability.Denied,
                selectionActive = false,
            ),
        )
        assertEquals(
            VaultListWriteActionPolicy.Hide,
            vaultListWriteActionPolicy(
                capability = WriteCapability.Allowed,
                selectionActive = true,
            ),
        )
    }
}
