package com.mahdiwafy.keyvault.common.usecase

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.service.licensekey.model.LicenseEntitlement

interface PutCacheLicenseExpiry : (LicenseEntitlement.Expiry?) -> IO<Unit>
