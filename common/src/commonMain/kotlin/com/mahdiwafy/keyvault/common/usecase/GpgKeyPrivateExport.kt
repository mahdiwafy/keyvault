package com.mahdiwafy.keyvault.common.usecase

import com.mahdiwafy.keyvault.common.io.IO

interface GpgKeyPrivateExport : (GpgKeyPrivateExport.Request) -> IO<String?> {
    data class Request(
        val fingerprint: String,
        val privateKeyArmored: String,
    )
}
