package com.mahdiwafy.keyvault.common.service.credentialexchange

import com.mahdiwafy.keyvault.util.webauthn.crypto.PasskeyCrypto
import com.mahdiwafy.keyvault.util.webauthn.crypto.PasskeyKeyInspectionResult
import com.mahdiwafy.keyvault.util.webauthn.crypto.PasskeyKeyMaterial
import com.mahdiwafy.keyvault.util.webauthn.crypto.PasskeySignResult
import com.mahdiwafy.keyvault.util.webauthn.crypto.PasskeySignatureAlgorithm

/**
 * A [PasskeyCrypto] whose every entry point raises, standing in for the real
 * seam when the native backend cannot initialize: `NativeCrypto` throws out of
 * `inspect` rather than returning [PasskeyKeyInspectionResult.Error].
 *
 * A resilience fixture, the mirror of `FakeSshKeyPkcs8Exporter(error = ...)`:
 * reaching it must produce a counted passkey skip, never lose the account.
 */
class ThrowingPasskeyCrypto(
    private val error: Throwable = IllegalStateException("the passkey backend is unavailable"),
) : PasskeyCrypto {
    override val supportedAlgorithms: Set<PasskeySignatureAlgorithm> = emptySet()

    override fun generate(
        algorithm: PasskeySignatureAlgorithm,
    ): PasskeyKeyMaterial = throw error

    override fun inspect(
        privateKeyPkcs8: ByteArray,
    ): PasskeyKeyInspectionResult = throw error

    override fun sign(
        algorithm: PasskeySignatureAlgorithm,
        privateKeyPkcs8: ByteArray,
        data: ByteArray,
    ): PasskeySignResult = throw error
}
