package com.mahdiwafy.keyvault.common.service.sshagent

import com.mahdiwafy.keyvault.common.model.DSecret
import com.mahdiwafy.keyvault.common.service.agent.isEligibleForAgent
import com.mahdiwafy.keyvault.nativecrypto.NativeCryptoSsh

fun DSecret.isEligibleForSshAgent(): Boolean =
    type == DSecret.Type.SshKey && isEligibleForAgent() &&
        !sshKey?.privateKey.isNullOrBlank() &&
        isSupportedSshAgentKeyType(sshKey?.publicKey?.let(::extractSshKeyType))

internal fun SshAgentPublicKeyRow.isEligibleForSshAgent(): Boolean =
    canSign && isSupportedSshAgentKeyType(keyType)

/** The key types the native signer can sign with. */
private val supportedSshAgentKeyTypes = setOf(
    NativeCryptoSsh.ALGORITHM_SSH_ED25519,
    NativeCryptoSsh.ALGORITHM_SSH_RSA,
    NativeCryptoSsh.ALGORITHM_SSH_MLDSA44_ED25519,
    NativeCryptoSsh.ALGORITHM_ECDSA_SHA2_NISTP256,
    NativeCryptoSsh.ALGORITHM_ECDSA_SHA2_NISTP384,
    NativeCryptoSsh.ALGORITHM_ECDSA_SHA2_NISTP521,
)

private fun isSupportedSshAgentKeyType(keyType: String?): Boolean =
    keyType in supportedSshAgentKeyTypes
