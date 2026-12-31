package com.mahdiwafy.keyvault.common.service.credentialexchange

import com.mahdiwafy.keyvault.common.model.DSecret
import com.mahdiwafy.keyvault.common.service.credentialexchange.impl.CxfSecretMapper
import com.mahdiwafy.keyvault.common.service.credentialexchange.impl.mapImportSshKey
import com.mahdiwafy.keyvault.common.service.crypto.KeyPairGenerator
import com.mahdiwafy.keyvault.common.service.imports.sshCorpusGolden
import com.mahdiwafy.keyvault.common.service.imports.sshCorpusText
import com.mahdiwafy.keyvault.common.service.text.impl.Base64ServiceImpl
import com.mahdiwafy.keyvault.crypto.NativeKeyPairGenerator
import com.mahdiwafy.keyvault.crypto.NativeSshKeyImportService
import com.mahdiwafy.keyvault.crypto.NativeSshKeyPkcs8Exporter
import java.util.Base64
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertNotNull

/**
 * An SSH key goes through the real native PKCS#8 export and import of
 * Credential Exchange Format.
 */
class CxfSshKeyNativeRoundTripTest {
    private val generator = NativeKeyPairGenerator(Base64ServiceImpl())

    private val mapper = CxfSecretMapper(
        sshKeyPkcs8Exporter = NativeSshKeyPkcs8Exporter,
    )

    @Test
    fun `an ecdsa key survives a cxf export and import on every curve`() {
        KeyPairGenerator.EcdsaCurve.entries.forEach { curve ->
            val keyPair = generator.populate(generator.ecdsa(curve))

            val credential = assertNotNull(
                mapper.mapSshKey(
                    DSecret.SshKey(
                        privateKey = keyPair.privateKey.ssh,
                        publicKey = keyPair.publicKey.ssh,
                        fingerprint = keyPair.publicKey.fingerprint,
                    ),
                ),
                curve.name,
            )
            assertEquals(curve.type.sshAlgorithm, credential.keyType, curve.name)

            val imported = assertNotNull(
                mapImportSshKey(credential, NativeSshKeyImportService),
                curve.name,
            )
            assertEquals(keyPair.publicKey.ssh, imported.sshKey.publicKey, curve.name)
            assertEquals(keyPair.publicKey.fingerprint, imported.sshKey.fingerprint, curve.name)
        }
    }

    @Test
    fun `an ecdsa key is exported as the pkcs8 form of openssl`() {
        val credential = assertNotNull(
            mapper.mapSshKey(
                DSecret.SshKey(
                    privateKey = sshCorpusText("openssh/id_ecdsa_p384"),
                    publicKey = sshCorpusGolden("keyvault-ecdsa-p384")[2],
                ),
            ),
        )

        assertEquals("ecdsa-sha2-nistp384", credential.keyType)
        assertContentEquals(
            Base64.getMimeDecoder().decode(OPENSSL_PKCS8_P384),
            Base64.getUrlDecoder().decode(credential.privateKey),
        )
    }

    private companion object {
        // util/crypto/rust/crates/keyvault-crypto-core/tests/fixtures/ssh-ecdsa/pkcs8-p384-none.pem,
        // the `openssl pkcs8 -topk8 -nocrypt` form of openssh/id_ecdsa_p384.
        const val OPENSSL_PKCS8_P384 =
            "MIG2AgEAMBAGByqGSM49AgEGBSuBBAAiBIGeMIGbAgEBBDC7HRA9uSWCSjHMKVzL" +
                "6EwVcneHhoxA9J92uTnUhNIVStkzqaGdFMR+lv6nftFodCKhZANiAAQr7TcKea7F" +
                "n4t8ZA0jhVKGPpBuifg3G6Sg7slpr1+OsUBNYgaMTI0tYmuRNuR0DlBU1JO/gkIz" +
                "lCkWn7EWgnSJI/3MfxnHQWSW8ySE7DEFffJjnUDSRjIEhAsjTDwV5wQ="
    }
}
