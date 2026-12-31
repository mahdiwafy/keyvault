package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.service.licensekey.LicenseManager
import com.mahdiwafy.keyvault.common.service.licensekey.model.LicenseEntitlement
import com.mahdiwafy.keyvault.common.usecase.GetClaimedLicenseEntitlement
import kotlinx.coroutines.flow.Flow

class GetClaimedLicenseEntitlementImpl(
    private val licenseManager: LicenseManager,
) : GetClaimedLicenseEntitlement {
    override fun invoke(
    ): Flow<LicenseEntitlement?> = licenseManager.claimed
}
