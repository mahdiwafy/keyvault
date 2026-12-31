package com.mahdiwafy.keyvault.common.service.licensekey

internal actual fun platformLicenseSignatureVerifier(): LicenseSignatureVerifier = EcdsaP256LicenseSignatureVerifier()
