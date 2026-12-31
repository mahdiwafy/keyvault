package com.mahdiwafy.keyvault.common.usecase

import com.mahdiwafy.keyvault.common.model.DGeneratorEmailRelay
import kotlinx.coroutines.flow.Flow

/**
 * Provides a list of all available email
 * relays.
 */
interface GetEmailRelays : () -> Flow<List<DGeneratorEmailRelay>>
