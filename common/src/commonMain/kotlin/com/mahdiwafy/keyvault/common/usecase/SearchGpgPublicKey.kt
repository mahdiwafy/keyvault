package com.mahdiwafy.keyvault.common.usecase

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.model.DGpgKeyserverResult
import com.mahdiwafy.keyvault.common.model.SearchGpgPublicKeyRequest

interface SearchGpgPublicKey : (SearchGpgPublicKeyRequest) -> IO<List<DGpgKeyserverResult>>
