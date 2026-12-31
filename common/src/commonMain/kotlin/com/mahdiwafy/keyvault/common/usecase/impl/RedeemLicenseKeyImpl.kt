package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.service.licensekey.LicenseManager
import com.mahdiwafy.keyvault.common.service.licensekey.model.LicenseEntitlement
import com.mahdiwafy.keyvault.common.usecase.RedeemLicenseKey

class RedeemLicenseKeyImpl(
    private val licenseManager: LicenseManager,
) : RedeemLicenseKey {
    override fun invoke(
        licenseKey: String,
    ): IO<LicenseEntitlement> = licenseManager
        .redeem(licenseKey)
}
