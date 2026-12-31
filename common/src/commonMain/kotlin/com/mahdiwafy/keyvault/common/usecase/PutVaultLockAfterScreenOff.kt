package com.mahdiwafy.keyvault.common.usecase

import com.mahdiwafy.keyvault.common.io.IO

interface PutVaultLockAfterScreenOff : (Boolean) -> IO<Unit>
