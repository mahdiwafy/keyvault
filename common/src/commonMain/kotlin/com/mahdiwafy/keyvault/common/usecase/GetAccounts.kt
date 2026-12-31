package com.mahdiwafy.keyvault.common.usecase

import com.mahdiwafy.keyvault.common.model.DAccount
import kotlinx.coroutines.flow.Flow

/**
 * Provides a list of all available on the
 * device accounts.
 */
interface GetAccounts : () -> Flow<List<DAccount>>
