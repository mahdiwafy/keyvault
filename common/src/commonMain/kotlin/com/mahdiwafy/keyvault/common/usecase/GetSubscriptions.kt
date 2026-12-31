package com.mahdiwafy.keyvault.common.usecase

import com.mahdiwafy.keyvault.common.model.Subscription
import kotlinx.coroutines.flow.Flow

interface GetSubscriptions : () -> Flow<List<Subscription>?>
