package com.mahdiwafy.keyvault.common.usecase

import arrow.core.Either
import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.model.AccountId

interface SyncAll : () -> IO<Map<AccountId, Either<Throwable, Unit>>>
