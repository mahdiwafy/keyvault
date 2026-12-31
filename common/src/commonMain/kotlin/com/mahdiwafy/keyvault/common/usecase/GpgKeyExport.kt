package com.mahdiwafy.keyvault.common.usecase

import com.mahdiwafy.keyvault.common.io.IO

interface GpgKeyExport : (GpgKeyExport.Request) -> IO<String?> {
    data class Request(
        val fingerprint: String,
        val publicKeyArmored: String,
        val privateKeyArmored: String,
    )
}
