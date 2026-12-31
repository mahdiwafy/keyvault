package com.mahdiwafy.keyvault.common.usecase

import com.mahdiwafy.keyvault.common.model.DFolder
import kotlinx.coroutines.flow.Flow

/**
 * Provides a list of all available on the
 * device accounts.
 */
interface GetFolders : () -> Flow<List<DFolder>>
