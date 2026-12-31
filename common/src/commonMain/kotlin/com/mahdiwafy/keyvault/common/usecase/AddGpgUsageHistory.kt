package com.mahdiwafy.keyvault.common.usecase

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.model.AddGpgUsageHistoryRequest

interface AddGpgUsageHistory : (
    AddGpgUsageHistoryRequest,
) -> IO<Unit>
