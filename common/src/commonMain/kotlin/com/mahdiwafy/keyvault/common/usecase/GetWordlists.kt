package com.mahdiwafy.keyvault.common.usecase

import com.mahdiwafy.keyvault.common.model.DGeneratorWordlist
import kotlinx.coroutines.flow.Flow

/**
 * Provides a list of all available
 * passphrase wordlists.
 */
interface GetWordlists : () -> Flow<List<DGeneratorWordlist>>
