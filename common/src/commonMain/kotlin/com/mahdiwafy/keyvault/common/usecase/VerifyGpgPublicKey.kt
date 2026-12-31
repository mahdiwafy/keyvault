package com.mahdiwafy.keyvault.common.usecase

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.model.GpgKeyserverVerifyStatus
import com.mahdiwafy.keyvault.common.model.VerifyGpgPublicKeyRequest

interface VerifyGpgPublicKey : (
    VerifyGpgPublicKeyRequest,
) -> IO<GpgKeyserverVerifyStatus>
