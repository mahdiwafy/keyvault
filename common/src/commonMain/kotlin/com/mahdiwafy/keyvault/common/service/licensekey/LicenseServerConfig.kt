package com.mahdiwafy.keyvault.common.service.licensekey

/**
 * @author Wafy
 */
data class LicenseServerConfig(
    val baseUrl: String,
) {
    companion object {
        const val DEFAULT_BASE_URL = "https://license.keyvault.mahdiwafy.my.id"

        val Default = LicenseServerConfig(
            baseUrl = DEFAULT_BASE_URL,
        )
    }
}