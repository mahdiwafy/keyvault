package com.mahdiwafy.keyvault.common.usecase

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.model.AccountId
import com.mahdiwafy.keyvault.common.model.ArgbColor

interface PutAccountColorById : (
    Map<AccountId, ArgbColor>,
) -> IO<Unit>
