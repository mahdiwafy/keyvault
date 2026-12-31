package com.mahdiwafy.keyvault.common.service.subscription

import com.mahdiwafy.keyvault.common.model.Product
import com.mahdiwafy.keyvault.common.model.RichResult
import com.mahdiwafy.keyvault.common.model.Subscription
import kotlinx.coroutines.flow.Flow

interface SubscriptionService {
    fun purchased(): Flow<RichResult<Boolean>>

    fun subscriptions(): Flow<List<Subscription>?>

    fun products(): Flow<List<Product>?>
}
