package com.mahdiwafy.keyvault.common.usecase

import com.mahdiwafy.keyvault.common.model.DAppUpdate
import kotlinx.coroutines.flow.Flow

/**
 * Emits the newer release the user should know about, or `null`
 * if there is none. Uses the releases the last check found.
 */
interface GetAppUpdate : () -> Flow<DAppUpdate?>
