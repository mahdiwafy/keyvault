package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.service.urlblock.impl.UrlBlockRepositoryExposed
import com.mahdiwafy.keyvault.common.usecase.GetAutofillBlockedUrisExposed

class GetAutofillBlockedUrisExposedImpl(
    private val urlBlockRepositoryExposed: UrlBlockRepositoryExposed,
) : GetAutofillBlockedUrisExposed {
    override fun invoke() = urlBlockRepositoryExposed
        .get()
}
