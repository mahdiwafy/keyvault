package com.mahdiwafy.keyvault.common.usecase

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.model.FolderOwnership2

interface MoveCipherToFolderById : (
    Set<String>,
    FolderOwnership2,
) -> IO<Unit>
