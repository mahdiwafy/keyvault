package com.mahdiwafy.keyvault.common.usecase

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.service.licensekey.model.LicenseEntitlement

/**
 * License redeeming: refreshes the stored entitlement when it may be stale.
 */
interface RefreshLicense : () -> IO<LicenseEntitlement?>
