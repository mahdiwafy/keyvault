package com.mahdiwafy.keyvault.copy

import com.mahdiwafy.keyvault.common.model.Product
import com.mahdiwafy.keyvault.common.model.RichResult
import com.mahdiwafy.keyvault.common.model.Subscription
import com.mahdiwafy.keyvault.common.service.subscription.SubscriptionService
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

object SubscriptionServiceIos : SubscriptionService {
    override fun purchased(): Flow<RichResult<Boolean>> =
        flowOf(RichResult.Success(false))

    override fun subscriptions(): Flow<List<Subscription>?> =
        flowOf(emptyList())

    override fun products(): Flow<List<Product>?> =
        flowOf(emptyList())
}
