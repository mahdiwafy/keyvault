package com.mahdiwafy.keyvault.common.usecase

import kotlinx.coroutines.flow.Flow

/**
 * @author Wafy
 */
interface GetShouldRequestAppReview : () -> Flow<Boolean>
