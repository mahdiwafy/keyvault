package com.mahdiwafy.keyvault.common.usecase

import com.mahdiwafy.keyvault.common.service.licensekey.model.LicenseEntitlement
import kotlinx.coroutines.flow.Flow

/**
 * License redeeming: observes the manually redeemed entitlement.
 */
interface GetLicenseEntitlement : () -> Flow<LicenseEntitlement?>
