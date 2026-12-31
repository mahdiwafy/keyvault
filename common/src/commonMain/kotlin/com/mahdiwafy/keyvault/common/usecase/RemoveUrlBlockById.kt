package com.mahdiwafy.keyvault.common.usecase

import com.mahdiwafy.keyvault.common.io.IO

interface RemoveUrlBlockById : (
    Set<String>,
) -> IO<Unit>
