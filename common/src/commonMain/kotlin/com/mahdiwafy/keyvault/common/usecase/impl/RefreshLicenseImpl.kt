package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.service.licensekey.LicenseManager
import com.mahdiwafy.keyvault.common.service.licensekey.model.LicenseEntitlement
import com.mahdiwafy.keyvault.common.usecase.RefreshLicense

class RefreshLicenseImpl(
    private val licenseManager: LicenseManager,
) : RefreshLicense {
    override fun invoke(
    ): IO<LicenseEntitlement?> = licenseManager
        .refreshRedeemedIfNeeded()
}
