package com.mahdiwafy.keyvault.feature.send

import com.mahdiwafy.keyvault.common.model.DSend
import com.mahdiwafy.keyvault.feature.home.settings.accounts.model.AccountType
import com.mahdiwafy.keyvault.keyvault.test.createAccount
import com.mahdiwafy.keyvault.keyvault.test.createProfile
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class SendListStateProducerTest {
    @Test
    fun `premium bitwarden account enables file sends`() {
        val result = hasEligibleAccountForSendType(
            accounts = listOf(
                createAccount(
                    id = "account-1",
                    type = AccountType.BITWARDEN,
                ),
            ),
            profiles = listOf(
                createProfile(
                    accountId = "account-1",
                    premium = true,
                ),
            ),
            type = DSend.Type.File,
        )

        assertTrue(result)
    }

    @Test
    fun `file sends stay hidden without a premium bitwarden account`() {
        val result = hasEligibleAccountForSendType(
            accounts = listOf(
                createAccount(
                    id = "account-1",
                    type = AccountType.BITWARDEN,
                ),
                createAccount(
                    id = "account-2",
                    type = AccountType.KEEPASS,
                ),
            ),
            profiles = listOf(
                createProfile(
                    accountId = "account-1",
                    premium = false,
                ),
                createProfile(
                    accountId = "account-2",
                    premium = true,
                ),
            ),
            type = DSend.Type.File,
        )

        assertFalse(result)
    }
}
