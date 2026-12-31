package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.service.licensekey.LicenseManager
import com.mahdiwafy.keyvault.common.usecase.RemoveLicense

class RemoveLicenseImpl(
    private val licenseManager: LicenseManager,
) : RemoveLicense {
    override fun invoke(): IO<Unit> = licenseManager.clearRedeemed()
}
