package com.mahdiwafy.keyvault.common.usecase

import com.mahdiwafy.keyvault.common.io.IO

interface RemovePrivilegedAppById : (
    Set<String>,
) -> IO<Unit>
