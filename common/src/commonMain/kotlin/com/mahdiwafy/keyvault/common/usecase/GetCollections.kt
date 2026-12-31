package com.mahdiwafy.keyvault.common.usecase

import com.mahdiwafy.keyvault.common.model.DCollection
import kotlinx.coroutines.flow.Flow

/**
 * Provides a list of all available on the
 * device collections.
 */
interface GetCollections : () -> Flow<List<DCollection>>
