package com.mahdiwafy.keyvault.common.usecase

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.model.UploadGpgPublicKeyRequest
import com.mahdiwafy.keyvault.common.model.UploadGpgPublicKeyResult

interface UploadGpgPublicKey : (
    UploadGpgPublicKeyRequest,
) -> IO<UploadGpgPublicKeyResult>
