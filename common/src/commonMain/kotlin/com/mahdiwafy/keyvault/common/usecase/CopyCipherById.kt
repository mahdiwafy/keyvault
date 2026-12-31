package com.mahdiwafy.keyvault.common.usecase

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.model.create.CreateRequest

interface CopyCipherById : (
    Map<String, CreateRequest.Ownership2>,
) -> IO<Unit>
