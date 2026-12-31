package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.service.subscription.SubscriptionService
import com.mahdiwafy.keyvault.common.usecase.GetProducts

class GetProductsImpl(
    private val subscriptionService: SubscriptionService,
) : GetProducts {
    override fun invoke() = subscriptionService.products()
}
