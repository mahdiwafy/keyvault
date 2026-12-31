package com.mahdiwafy.keyvault.common.service.crypto

import com.mahdiwafy.keyvault.common.model.DSecret
import com.mahdiwafy.keyvault.common.service.gpgagent.getGpgAgentPublicKeyArmored

internal fun Iterable<DSecret>.toGpgRevocationKeyCandidates(): List<GpgOpenPgpPublicKey> =
    asSequence()
        .filterNot { cipher -> cipher.deleted }
        .mapNotNull { cipher ->
            cipher.getGpgAgentPublicKeyArmored()
                ?.takeIf(String::isNotBlank)
        }
        .distinct()
        .map(::GpgOpenPgpPublicKey)
        .toList()
