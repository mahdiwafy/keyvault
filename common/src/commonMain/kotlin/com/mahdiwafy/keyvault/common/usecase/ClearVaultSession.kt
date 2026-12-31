package com.mahdiwafy.keyvault.common.usecase

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.model.LockReason
import com.mahdiwafy.keyvault.feature.localization.TextHolder

interface ClearVaultSession : (LockReason, TextHolder) -> IO<Unit>
