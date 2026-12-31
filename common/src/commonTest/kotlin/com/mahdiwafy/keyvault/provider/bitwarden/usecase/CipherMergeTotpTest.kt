package com.mahdiwafy.keyvault.provider.bitwarden.usecase

import com.mahdiwafy.keyvault.common.model.DSecret
import com.mahdiwafy.keyvault.keyvault.test.createSecret
import kotlin.test.Test
import kotlin.test.assertEquals

class CipherMergeTotpTest {
    @Test
    fun `merge keeps a one-time password that KeyVault can not parse`() {
        val first = createSecret(
            id = "first",
            login = DSecret.Login(username = "user"),
        )
        val second = createSecret(
            id = "second",
            login = DSecret.Login(totpUnsupported = UNSUPPORTED_TOTP),
        )

        val merged = CipherMergeImpl()(listOf(first, second))

        assertEquals(UNSUPPORTED_TOTP, merged.login?.totpRaw)
    }
}

private const val UNSUPPORTED_TOTP = "otpauth://totp/Example?secret=JBSWY3DPEHPK3PXP&digits=10"
