package com.mahdiwafy.keyvault.common.usecase

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.model.GeneratorContext
import com.mahdiwafy.keyvault.common.model.GetPasswordResult
import com.mahdiwafy.keyvault.common.model.PasswordGeneratorConfig

interface GetPassword : (
    GeneratorContext,
    PasswordGeneratorConfig,
) -> IO<GetPasswordResult?>
