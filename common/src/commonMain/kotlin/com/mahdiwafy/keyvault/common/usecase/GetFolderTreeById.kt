package com.mahdiwafy.keyvault.common.usecase

import com.mahdiwafy.keyvault.common.model.DFolderTree
import kotlinx.coroutines.flow.Flow

interface GetFolderTreeById : (
    String,
) -> Flow<DFolderTree?>
