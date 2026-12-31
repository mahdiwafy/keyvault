package com.mahdiwafy.keyvault.common.usecase

import com.mahdiwafy.keyvault.common.model.DGlobalUrlOverride
import kotlinx.coroutines.flow.Flow

/**
 * Provides a list of all available
 * global url overrides.
 */
interface GetUrlOverrides : () -> Flow<List<DGlobalUrlOverride>>
