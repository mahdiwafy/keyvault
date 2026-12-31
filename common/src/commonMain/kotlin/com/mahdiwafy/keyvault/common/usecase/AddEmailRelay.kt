package com.mahdiwafy.keyvault.common.usecase

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.model.DGeneratorEmailRelay

interface AddEmailRelay : (DGeneratorEmailRelay) -> IO<Unit>
