package com.mahdiwafy.keyvault.common.usecase

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.service.licensekey.model.LicenseEntitlement

/**
 * License redeeming: validates and stores a manually entered or store-issued key.
 */
interface RedeemLicenseKey : (String) -> IO<LicenseEntitlement>
