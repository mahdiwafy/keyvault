package com.mahdiwafy.keyvault.common.usecase

import com.mahdiwafy.keyvault.common.model.DPrivilegedApp
import kotlinx.coroutines.flow.Flow

/**
 * Provides a list of all available
 * privileged apps.
 */
interface GetPrivilegedApps : () -> Flow<List<DPrivilegedApp>>
