package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.service.licensekey.LicenseManager
import com.mahdiwafy.keyvault.common.service.licensekey.model.LicenseEntitlement
import com.mahdiwafy.keyvault.common.usecase.GetLicenseEntitlement
import kotlinx.coroutines.flow.Flow

class GetLicenseEntitlementImpl(
    private val licenseManager: LicenseManager,
) : GetLicenseEntitlement {
    override fun invoke(
    ): Flow<LicenseEntitlement?> = licenseManager.redeemed
}
