package com.mahdiwafy.keyvault.common.usecase

import com.mahdiwafy.keyvault.common.model.DMeta
import kotlinx.coroutines.flow.Flow

/**
 * Provides a list of all available on the
 * device metadata.
 */
interface GetMetas : () -> Flow<List<DMeta>>
