package com.mahdiwafy.keyvault.common.usecase

import com.mahdiwafy.keyvault.common.model.DTag
import kotlinx.coroutines.flow.Flow

/**
 * Provides a list of all available on the
 * device tags.
 */
interface GetTags : () -> Flow<List<DTag>>
