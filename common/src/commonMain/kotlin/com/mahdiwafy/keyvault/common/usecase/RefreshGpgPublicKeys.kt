package com.mahdiwafy.keyvault.common.usecase

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.model.RefreshGpgPublicKeysRequest
import com.mahdiwafy.keyvault.common.model.RefreshGpgPublicKeysResult

interface RefreshGpgPublicKeys : (RefreshGpgPublicKeysRequest) -> IO<RefreshGpgPublicKeysResult>
