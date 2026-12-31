package com.mahdiwafy.keyvault.core.session.usecase

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.model.AuthResult
import com.mahdiwafy.keyvault.common.model.MasterPassword

typealias AuthMasterKeyUseCase = (MasterPassword) -> IO<AuthResult>
