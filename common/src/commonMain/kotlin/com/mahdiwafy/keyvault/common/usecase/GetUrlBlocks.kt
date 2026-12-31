package com.mahdiwafy.keyvault.common.usecase

import com.mahdiwafy.keyvault.common.model.DGlobalUrlBlock
import kotlinx.coroutines.flow.Flow

/**
 * Provides a list of all available
 * global url blocks.
 */
interface GetUrlBlocks : () -> Flow<List<DGlobalUrlBlock>>
