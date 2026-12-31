package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.service.subscription.SubscriptionService
import com.mahdiwafy.keyvault.common.usecase.GetSubscriptions

class GetSubscriptionsImpl(
    private val subscriptionService: SubscriptionService,
) : GetSubscriptions {
    override fun invoke() = subscriptionService.subscriptions()
}
