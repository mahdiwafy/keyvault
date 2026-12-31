package com.mahdiwafy.keyvault.common.usecase

import com.mahdiwafy.keyvault.common.model.DProfile
import kotlinx.coroutines.flow.Flow

/**
 * Provides a list of all available on the
 * device profiles.
 */
interface GetProfiles : () -> Flow<List<DProfile>>
