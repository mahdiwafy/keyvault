package com.mahdiwafy.keyvault.common.usecase

import com.mahdiwafy.keyvault.common.model.DGpgKeyserverState
import kotlinx.coroutines.flow.Flow

/**
 * Observes the keyserver metadata of the key
 * with the given fingerprint.
 */
interface GetGpgKeyserverState : (String) -> Flow<DGpgKeyserverState?>
