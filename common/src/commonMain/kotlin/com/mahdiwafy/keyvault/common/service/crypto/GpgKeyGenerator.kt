package com.mahdiwafy.keyvault.common.service.crypto

import com.mahdiwafy.keyvault.common.model.GeneratedGpgKey
import com.mahdiwafy.keyvault.common.model.GpgKeyConfig

interface GpgKeyGenerator {
    fun generate(
        config: GpgKeyConfig,
    ): GeneratedGpgKey
}

object GpgKeyGeneratorUnsupported : GpgKeyGenerator {
    override fun generate(
        config: GpgKeyConfig,
    ): GeneratedGpgKey = throw UnsupportedOperationException(
        "GPG key generation is not supported on this platform.",
    )
}
