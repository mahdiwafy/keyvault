package com.mahdiwafy.keyvault.crypto

import com.mahdiwafy.keyvault.common.model.KeyPair
import com.mahdiwafy.keyvault.common.service.crypto.SshKeyImportError
import com.mahdiwafy.keyvault.common.service.crypto.SshKeyImportRequest
import com.mahdiwafy.keyvault.common.service.crypto.SshKeyImportResult
import com.mahdiwafy.keyvault.common.service.crypto.SshKeyImportService
import com.mahdiwafy.keyvault.nativecrypto.NativeCrypto
import com.mahdiwafy.keyvault.nativecrypto.NativeSshKeyMaterial
import com.mahdiwafy.keyvault.nativecrypto.NativeSshPrivateKeyImportError
import com.mahdiwafy.keyvault.nativecrypto.NativeSshPrivateKeyImportResult

object NativeSshKeyImportService : SshKeyImportService {
    override fun import(
        request: SshKeyImportRequest,
    ): SshKeyImportResult {
        val result = NativeCrypto.ssh.importPrivateKey(
            content = request.content,
            passphrase = request.passphrase,
        )
        return when (result) {
            is NativeSshPrivateKeyImportResult.Success -> result.keyMaterial.toKeyPairResult()
            is NativeSshPrivateKeyImportResult.NeedsPassphrase ->
                SshKeyImportResult.NeedsPassphrase(result.formatLabel)

            is NativeSshPrivateKeyImportResult.Error -> SshKeyImportResult.Error(
                reason = result.reason.toDomain(),
            )
        }
    }

    private fun NativeSshKeyMaterial.toKeyPairResult(): SshKeyImportResult.Success = try {
        val description = NativeCrypto.ssh.describe(
            type = type,
            privateKey = privateKey,
            publicKey = publicKey,
        )
        val domainType = type.toDomain()
        SshKeyImportResult.Success(
            KeyPair(
                type = domainType,
                publicKey = KeyPair.KeyParameter(
                    encoded = publicKey,
                    type = domainType,
                    ssh = description.publicKeyOpenSsh,
                    fingerprint = description.publicFingerprint,
                ),
                privateKey = KeyPair.KeyParameter(
                    encoded = privateKey,
                    type = domainType,
                    ssh = description.privateKeyPem,
                    fingerprint = description.privateFingerprint,
                ),
            ),
        )
    } catch (failure: Throwable) {
        privateKey.fill(0)
        publicKey.fill(0)
        throw failure
    }
}

private fun NativeSshPrivateKeyImportError.toDomain(): SshKeyImportError = when (this) {
    NativeSshPrivateKeyImportError.UNSUPPORTED_FORMAT -> SshKeyImportError.UnsupportedFormat
    NativeSshPrivateKeyImportError.UNSUPPORTED_ALGORITHM -> SshKeyImportError.UnsupportedAlgorithm
    NativeSshPrivateKeyImportError.INVALID_PASSPHRASE -> SshKeyImportError.InvalidPassphrase
    NativeSshPrivateKeyImportError.MALFORMED_KEY -> SshKeyImportError.MalformedKey
}
