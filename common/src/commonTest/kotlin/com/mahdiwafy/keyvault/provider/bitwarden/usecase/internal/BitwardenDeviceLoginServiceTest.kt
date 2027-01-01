package com.mahdiwafy.keyvault.provider.bitwarden.usecase.internal

import com.mahdiwafy.keyvault.common.service.crypto.KeyPairGenerator
import com.mahdiwafy.keyvault.common.service.text.impl.Base64ServiceImpl
import com.mahdiwafy.keyvault.crypto.NativeKeyPairGenerator
import com.mahdiwafy.keyvault.crypto.NativeSshKeyPkcs8Exporter
import com.mahdiwafy.keyvault.nativecrypto.NativeCryptoPrimitives
import com.mahdiwafy.keyvault.nativecrypto.NativeRsaOaepHash
import com.mahdiwafy.keyvault.provider.bitwarden.entity.AuthRequestCreateResponse
import com.mahdiwafy.keyvault.provider.bitwarden.entity.AuthRequestEntity
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlinx.serialization.json.Json

class BitwardenDeviceLoginServiceTest {
    private val base64 = Base64ServiceImpl()
    private val json = Json { ignoreUnknownKeys = true }

    @Test
    fun `approved user key decrypts with the ephemeral private key`() {
        val generator = NativeKeyPairGenerator(base64)
        val keyPair = generator.populate(
            generator.rsa(KeyPairGenerator.RsaLength.B2048),
        )
        val privateKeyPkcs8 = NativeSshKeyPkcs8Exporter
            .exportPkcs8(keyPair.privateKey.ssh, keyPair.publicKey.ssh)
            ?.der
            ?: error("PKCS8 export failed")
        val publicKeySpki = NativeCryptoPrimitives
            .rsaPublicKeySpkiFromPkcs8(privateKeyPkcs8)
        val userKey = ByteArray(64) { it.toByte() }
        // What the approving device sends: EncString type 4,
        // RSA-OAEP-SHA1 to the request public key.
        val encrypted = "4." + base64.encodeToString(
            NativeCryptoPrimitives.rsaOaepEncrypt(
                publicKeySpki = publicKeySpki,
                plaintext = userKey,
                hash = NativeRsaOaepHash.SHA_1,
            ),
        )

        val decrypted = decryptDeviceLoginUserKey(
            base64Service = base64,
            privateKeyPkcs8 = privateKeyPkcs8,
            encryptedUserKey = encrypted,
        )

        assertContentEquals(userKey, decrypted)
    }

    @Test
    fun `unsupported key type is refused`() {
        assertFailsWith<IllegalStateException> {
            decryptDeviceLoginUserKey(base64, ByteArray(1), "2.aaaa")
        }
    }

    @Test
    fun `create and response entities parse both casings`() {
        val created = json.decodeFromString<AuthRequestCreateResponse>(
            """{"Id":"req-1","PublicKey":"pk"}""",
        )
        assertEquals("req-1", created.id)

        val answer = json.decodeFromString<AuthRequestEntity>(
            """
            {
              "id": "req-1",
              "publicKey": "pk",
              "creationDate": "2027-01-01T00:00:00Z",
              "responseDate": "2027-01-01T00:01:00Z",
              "requestApproved": true,
              "key": "4.encrypted"
            }
            """.trimIndent(),
        )
        assertEquals(true, answer.requestApproved)
        assertEquals("4.encrypted", answer.key)
    }
}
