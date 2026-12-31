package com.mahdiwafy.keyvault.common.usecase

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.model.AccountId

interface PutAccountMasterPasswordHintById : (
    Map<AccountId, String?>,
) -> IO<Unit>
