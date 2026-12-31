package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.service.settings.SettingsReadRepository
import com.mahdiwafy.keyvault.common.usecase.GetCacheLicenseExpiry
import kotlinx.coroutines.flow.distinctUntilChanged

class GetCacheLicenseExpiryImpl(
    settingsReadRepository: SettingsReadRepository,
) : GetCacheLicenseExpiry {
    private val sharedFlow = settingsReadRepository
        .getCacheLicenseExpiry()
        .distinctUntilChanged()

    override fun invoke() = sharedFlow
}
