package com.mahdiwafy.keyvault.common.usecase

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.model.DGlobalUrlBlock

interface AddUrlBlock : (DGlobalUrlBlock) -> IO<Unit>
