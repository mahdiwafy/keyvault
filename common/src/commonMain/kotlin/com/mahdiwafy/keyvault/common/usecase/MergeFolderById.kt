package com.mahdiwafy.keyvault.common.usecase

import com.mahdiwafy.keyvault.common.io.IO

interface MergeFolderById : (
    Set<String>,
    String,
) -> IO<Unit>
