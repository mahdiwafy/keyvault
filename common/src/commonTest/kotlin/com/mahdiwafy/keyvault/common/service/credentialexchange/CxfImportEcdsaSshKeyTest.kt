package com.mahdiwafy.keyvault.common.service.credentialexchange

import com.mahdiwafy.keyvault.common.model.KeyPair
import com.mahdiwafy.keyvault.common.service.credentialexchange.impl.mapImportSshKey
import com.mahdiwafy.keyvault.common.service.credentialexchange.model.CxfCredential
import com.mahdiwafy.keyvault.common.service.crypto.SshKeyImportResult
import com.mahdiwafy.keyvault.keyvault.test.FakeSshKeyImportService
import com.mahdiwafy.keyvault.keyvault.test.fakeSshKeyPair
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull

class CxfImportEcdsaSshKeyTest {
    @Test
    fun `ssh key accepts an ecdsa key on the declared curve`() {
        listOf(
            "ecdsa-sha2-nistp256" to KeyPair.Type.ECDSA_P256,
            "ecdsa-sha2-nistp384" to KeyPair.Type.ECDSA_P384,
            "ecdsa-sha2-nistp521" to KeyPair.Type.ECDSA_P521,
        ).forEach { (keyType, type) ->
            val service = FakeSshKeyImportService(
                result = SshKeyImportResult.Success(
                    fakeSshKeyPair(
                        type = type,
                        publicKeyOpenSsh = "$keyType AAAAE2VjZHNh",
                    ),
                ),
            )

            val imported = mapImportSshKey(
                credential = CxfCredential.SshKey(
                    keyType = keyType,
                    privateKey = "AAECAwQFBg",
                ),
                sshKeyImportService = service,
            )
            assertNotNull(imported, keyType)
            assertEquals("$keyType AAAAE2VjZHNh", imported.sshKey.publicKey, keyType)
        }
    }
}
