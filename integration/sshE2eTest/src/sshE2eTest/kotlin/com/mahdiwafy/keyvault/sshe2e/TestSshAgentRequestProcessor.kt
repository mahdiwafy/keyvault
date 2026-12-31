package com.mahdiwafy.keyvault.sshe2e

import com.mahdiwafy.keyvault.common.service.agent.CallerIdentity
import com.mahdiwafy.keyvault.common.service.sshagent.SshAgentMessages
import com.mahdiwafy.keyvault.common.service.sshagent.SshAgentRequestProcessor
import com.mahdiwafy.keyvault.common.service.sshagent.sshPublicKeysMatch
import com.mahdiwafy.keyvault.nativecrypto.NativeCrypto

class TestSshAgentRequestProcessor(
    private val keys: List<TestSshKey>,
) : SshAgentRequestProcessor {
    override suspend fun listKeys(
        caller: CallerIdentity?,
    ): SshAgentRequestProcessor.ListKeysResult =
        SshAgentRequestProcessor.ListKeysResult.Success(
            response = SshAgentMessages.ListKeysResponse(
                // Like KeyVault, list the certificates before the keys.
                keys = keys.mapNotNull { key ->
                    val certificate = key.certificate
                        ?: return@mapNotNull null
                    SshAgentMessages.SshKey(
                        name = key.name,
                        publicKey = certificate,
                        keyType = certificate.substringBefore(' '),
                        fingerprint = key.fingerprint,
                    )
                } + keys.map { key ->
                    SshAgentMessages.SshKey(
                        name = key.name,
                        publicKey = key.publicKey,
                        keyType = key.keyType,
                        fingerprint = key.fingerprint,
                    )
                },
            ),
        )

    override suspend fun signData(
        request: SshAgentMessages.SignDataRequest,
    ): SshAgentRequestProcessor.SignDataResult {
        val key = keys.firstOrNull { sshPublicKeysMatch(it.publicKey, request.publicKey) }
            ?: keys.firstOrNull { key ->
                key.certificate?.let { sshPublicKeysMatch(it, request.publicKey) } == true
            }
            ?: return SshAgentRequestProcessor.SignDataResult.KeyNotFound
        return try {
            SshAgentRequestProcessor.SignDataResult.Success(
                response = NativeCrypto.ssh.sign(
                    privateKeyPem = key.privateKeyPem,
                    publicKeyOpenSsh = key.publicKey,
                    data = request.data,
                    flags = request.flags,
                ).let { result ->
                    SshAgentMessages.SignDataResponse(
                        signature = result.signature,
                        algorithm = result.algorithm,
                    )
                },
            )
        } catch (e: Exception) {
            SshAgentRequestProcessor.SignDataResult.Failure(
                message = "sign failed: ${e.message}\n${e.stackTraceToString()}",
            )
        }
    }

}
