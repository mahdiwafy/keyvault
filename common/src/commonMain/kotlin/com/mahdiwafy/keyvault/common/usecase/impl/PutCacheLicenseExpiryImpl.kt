package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.service.licensekey.model.LicenseEntitlement
import com.mahdiwafy.keyvault.common.service.settings.SettingsReadWriteRepository
import com.mahdiwafy.keyvault.common.usecase.PutCacheLicenseExpiry

class PutCacheLicenseExpiryImpl(
    private val settingsReadWriteRepository: SettingsReadWriteRepository,
) : PutCacheLicenseExpiry {
    override fun invoke(expiry: LicenseEntitlement.Expiry?): IO<Unit> = settingsReadWriteRepository
        .setCacheLicenseExpiry(expiry)
}
