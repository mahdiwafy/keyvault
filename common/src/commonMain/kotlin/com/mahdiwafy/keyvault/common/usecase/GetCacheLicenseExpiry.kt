package com.mahdiwafy.keyvault.common.usecase

import com.mahdiwafy.keyvault.common.service.licensekey.model.LicenseEntitlement
import kotlinx.coroutines.flow.Flow

/**
 * The expiry of the redeemed license, kept outside of the vault
 * so it is known while the vault is locked.
 */
interface GetCacheLicenseExpiry : () -> Flow<LicenseEntitlement.Expiry?>
