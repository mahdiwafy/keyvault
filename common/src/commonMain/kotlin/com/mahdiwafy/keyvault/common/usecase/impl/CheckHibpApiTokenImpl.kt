package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.service.hibp.HibpRepository
import com.mahdiwafy.keyvault.common.usecase.CheckHibpApiToken

class CheckHibpApiTokenImpl(
    private val hibpRepository: HibpRepository,
) : CheckHibpApiToken {
    override fun invoke(token: String): IO<Unit> = hibpRepository
        .getSubscriptionStatus(apiToken = token)
}
