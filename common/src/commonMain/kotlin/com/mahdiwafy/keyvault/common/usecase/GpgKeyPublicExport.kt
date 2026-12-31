package com.mahdiwafy.keyvault.common.usecase

import com.mahdiwafy.keyvault.common.io.IO

interface GpgKeyPublicExport : (GpgKeyPublicExport.Request) -> IO<String?> {
    data class Request(
        val fingerprint: String,
        val publicKeyArmored: String,
    )
}
