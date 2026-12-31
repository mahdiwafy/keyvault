package com.mahdiwafy.keyvault.provider.bitwarden.usecase.internal

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.model.AccountId

interface AddKeePassAccount : (
    AddKeePassAccountParams,
) -> IO<AccountId>
