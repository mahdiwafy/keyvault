package com.mahdiwafy.keyvault.common.usecase

import com.mahdiwafy.keyvault.common.service.licensekey.model.LicenseEntitlement
import kotlinx.coroutines.flow.Flow

/**
 * License claiming: observes the latest store-claimed entitlement.
 */
interface GetClaimedLicenseEntitlement : () -> Flow<LicenseEntitlement?>
