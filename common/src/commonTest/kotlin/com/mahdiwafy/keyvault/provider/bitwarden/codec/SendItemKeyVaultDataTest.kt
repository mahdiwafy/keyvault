package com.mahdiwafy.keyvault.provider.bitwarden.codec

import com.mahdiwafy.keyvault.common.service.crypto.AsymmetricCryptoKey
import com.mahdiwafy.keyvault.common.service.text.impl.Base64ServiceImpl
import com.mahdiwafy.keyvault.core.store.bitwarden.BitwardenCipher
import com.mahdiwafy.keyvault.core.store.bitwarden.BitwardenSend
import com.mahdiwafy.keyvault.core.store.bitwarden.BitwardenService
import com.mahdiwafy.keyvault.core.store.bitwarden.VaultEntryIcon
import com.mahdiwafy.keyvault.crypto.NativeCipherEncryptor
import com.mahdiwafy.keyvault.crypto.NativeCryptoGenerator
import com.mahdiwafy.keyvault.provider.bitwarden.codec.transport.BitwardenPasskeyFieldCodec
import com.mahdiwafy.keyvault.provider.bitwarden.codec.transport.BitwardenTransportFields
import com.mahdiwafy.keyvault.provider.bitwarden.crypto.BitwardenAccountCrypto
import com.mahdiwafy.keyvault.provider.bitwarden.crypto.BitwardenKeyring
import com.mahdiwafy.keyvault.provider.bitwarden.crypto.BitwardenSymmetricKey
import com.mahdiwafy.keyvault.provider.bitwarden.crypto.EncStringCodec
import com.mahdiwafy.keyvault.keyvault.test.sealedItemSendEntity
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.time.Instant

/**
 * KeyVault keeps the data that a Bitwarden item has no member for in its
 * custom fields. An item send copies those fields, and KeyVault reads its
 * own data back out of them.
 */
class SendItemKeyVaultDataTest {
    private val base64Service = Base64ServiceImpl()
    private val cryptoGenerator = NativeCryptoGenerator()

    private val codec = EncStringCodec(
        cipherEncryptor = NativeCipherEncryptor(
            cryptoGenerator = cryptoGenerator,
            base64Service = base64Service,
        ),
        base64Service = base64Service,
    )

    private val crypto = BitwardenAccountCrypto(
        codec = codec,
        keyring = BitwardenKeyring(
            userKey = BitwardenSymmetricKey.of(
                base64Service.decode(BitwardenItemSendTestVectors.V1.userKey),
            ),
            // Sends never use the private key.
            privateKey = AsymmetricCryptoKey(ByteArray(0)),
            organizationKeys = emptyMap(),
            securityVersion = null,
        ),
    )

    private val userField = BitwardenCipher.Field(
        name = "user field",
        value = "user value",
        type = BitwardenCipher.Field.Type.Text,
    )

    private fun cipher(
        type: BitwardenCipher.Type,
        payload: BitwardenTransportFields.Payload,
        login: BitwardenCipher.Login? = null,
    ) = BitwardenCipher(
        accountId = "account",
        cipherId = "cipher",
        revisionDate = Instant.parse("2024-01-01T00:00:00Z"),
        service = BitwardenService(),
        name = "Shared",
        notes = null,
        favorite = false,
        reprompt = BitwardenCipher.RepromptType.None,
        type = type,
        login = login,
        secureNote = BitwardenCipher.SecureNote()
            .takeIf { type == BitwardenCipher.Type.SecureNote },
        fields = BitwardenTransportFields.encode(
            type = type,
            fields = listOf(userField),
            payload = payload,
        ).fields,
    )

    /** An item send of [item], sealed the way the official clients seal one. */
    private fun send(item: BitwardenCipher): BitwardenSend = crypto.decodeSend(
        cryptoGenerator = cryptoGenerator,
        accountId = "account",
        sendId = "send",
        entity = sealedItemSendEntity(
            codec = codec,
            cryptoGenerator = cryptoGenerator,
            userKey = crypto.keyring.userKey,
            id = "send",
            name = "Send",
            item = item,
            revisionDate = Instant.parse("2024-01-01T00:00:00Z"),
        ),
    )

    @Test
    fun `a gpg key reads back out of the fields`() {
        val gpgKey = BitwardenCipher.GpgKey(
            privateKeyArmored = "PRIVATE",
            publicKeyArmored = "PUBLIC",
            fingerprint = "FINGERPRINT",
        )
        val item = cipher(
            type = BitwardenCipher.Type.SecureNote,
            payload = BitwardenTransportFields.Payload(gpgKey = gpgKey),
        )

        val copy = assertNotNull(send(item).item?.cipher)

        assertEquals(BitwardenCipher.Type.GpgKey, copy.type)
        assertEquals("PUBLIC", copy.gpgKey?.publicKeyArmored)
        assertEquals("PRIVATE", copy.gpgKey?.privateKeyArmored)
        assertEquals(listOf(userField), copy.fields)
    }

    @Test
    fun `tags links and the icon read back out of the fields while passkey secrets leave them`() {
        val linkedId = "8b4a3e8c-2b6f-4f5e-9b1a-0c2d3e4f5a6b"
        val item = cipher(
            type = BitwardenCipher.Type.Login,
            payload = BitwardenTransportFields.Payload(
                customIcon = VaultEntryIcon.World,
                tags = listOf("work", "shared"),
                links = listOf(linkedId),
                passkeys = listOf(
                    BitwardenPasskeyFieldCodec.Secrets(
                        credentialId = "credential",
                        prfSecret = "secret",
                    ),
                ),
            ),
            // The official clients send the copy without its passkeys.
            login = BitwardenCipher.Login(uris = emptyList()),
        )

        val sent = assertNotNull(send(item).item)
        val copy = assertNotNull(sent.cipher)

        assertEquals(listOf("work", "shared"), copy.tags.map { it.name })
        assertEquals(listOf(linkedId), copy.links.map { it.remoteCipherId })
        assertEquals(VaultEntryIcon.World, copy.customIcon)
        assertEquals(listOf(userField), copy.fields)
    }
}
