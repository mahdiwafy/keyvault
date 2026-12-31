package com.mahdiwafy.keyvault.keyvault.test

import com.mahdiwafy.keyvault.common.model.GeneratedGpgKey
import com.mahdiwafy.keyvault.common.service.gpgagent.GpgAgentKeyMetadata

fun generatedGpgKey(
    privateKey: String = "PRIVATE",
    publicKey: String = "PUBLIC",
    fingerprint: String = "FINGERPRINT",
    metadata: GpgAgentKeyMetadata? = GpgAgentKeyMetadata(),
    userId: String = "KeyVault Test <test@example.com>",
    typeLabel: String = "OpenPGP",
): GeneratedGpgKey = GeneratedGpgKey(
    privateKeyArmored = privateKey,
    publicKeyArmored = publicKey,
    fingerprint = fingerprint,
    metadata = metadata,
    userId = userId,
    typeLabel = typeLabel,
)
