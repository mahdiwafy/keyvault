package com.mahdiwafy.keyvault.common.usecase

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.model.MasterKdf
import com.mahdiwafy.keyvault.common.model.MasterPassword
import com.mahdiwafy.keyvault.common.model.MasterPasswordHash
import com.mahdiwafy.keyvault.common.model.MasterPasswordSalt

interface GenerateMasterHashUseCase : (
    MasterPassword,
    MasterPasswordSalt,
    MasterKdf,
) -> IO<MasterPasswordHash>
