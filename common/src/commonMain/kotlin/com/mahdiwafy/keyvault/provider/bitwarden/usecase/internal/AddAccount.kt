package com.mahdiwafy.keyvault.provider.bitwarden.usecase.internal

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.model.AccountId
import com.mahdiwafy.keyvault.provider.bitwarden.ServerEnv
import com.mahdiwafy.keyvault.provider.bitwarden.ServerTwoFactorToken

interface AddAccount : (
    String?,
    ServerEnv,
    ServerTwoFactorToken?,
    String?,
    String,
    String,
) -> IO<AccountId>
