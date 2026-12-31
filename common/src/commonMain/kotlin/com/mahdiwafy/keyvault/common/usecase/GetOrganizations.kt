package com.mahdiwafy.keyvault.common.usecase

import com.mahdiwafy.keyvault.common.model.DOrganization
import kotlinx.coroutines.flow.Flow

/**
 * Provides a list of all available on the
 * device organizations.
 */
interface GetOrganizations : () -> Flow<List<DOrganization>>
