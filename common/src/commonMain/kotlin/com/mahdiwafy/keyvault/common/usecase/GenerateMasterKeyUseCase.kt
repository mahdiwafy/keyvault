package com.mahdiwafy.keyvault.common.usecase

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.model.MasterKey
import com.mahdiwafy.keyvault.common.model.MasterPassword
import com.mahdiwafy.keyvault.common.model.MasterPasswordHash

interface GenerateMasterKeyUseCase : (
    MasterPassword,
    MasterPasswordHash,
) -> IO<MasterKey>
