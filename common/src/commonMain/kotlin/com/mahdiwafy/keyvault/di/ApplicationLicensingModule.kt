package com.mahdiwafy.keyvault.di

import com.mahdiwafy.keyvault.common.service.license.LicenseService
import com.mahdiwafy.keyvault.common.service.license.impl.LicenseServiceImpl
import com.mahdiwafy.keyvault.common.service.licensekey.LicenseEntitlementProofVerifier
import com.mahdiwafy.keyvault.common.service.licensekey.LicenseRepository
import com.mahdiwafy.keyvault.common.service.licensekey.LicenseServerConfig
import com.mahdiwafy.keyvault.common.service.licensekey.decoder.Kg2LicenseKeyDecoder
import com.mahdiwafy.keyvault.common.service.licensekey.impl.LicenseRepositoryImpl
import com.mahdiwafy.keyvault.common.usecase.GetCacheLicenseExpiry
import com.mahdiwafy.keyvault.common.usecase.GetCachePremium
import com.mahdiwafy.keyvault.common.usecase.GetDebugPremium
import com.mahdiwafy.keyvault.common.usecase.GetLicensePremium
import com.mahdiwafy.keyvault.common.usecase.PutCacheLicenseExpiry
import com.mahdiwafy.keyvault.common.usecase.PutCachePremium
import com.mahdiwafy.keyvault.common.usecase.PutDebugPremium
import com.mahdiwafy.keyvault.common.usecase.impl.GetCacheLicenseExpiryImpl
import com.mahdiwafy.keyvault.common.usecase.impl.GetCachePremiumImpl
import com.mahdiwafy.keyvault.common.usecase.impl.GetDebugPremiumImpl
import com.mahdiwafy.keyvault.common.usecase.impl.GetVaultSessionLicensePremiumImpl
import com.mahdiwafy.keyvault.common.usecase.impl.PutCacheLicenseExpiryImpl
import com.mahdiwafy.keyvault.common.usecase.impl.PutCachePremiumImpl
import com.mahdiwafy.keyvault.common.usecase.impl.PutDebugPremiumImpl
import org.koin.core.qualifier.named
import org.koin.dsl.bind
import org.koin.dsl.module
import org.koin.plugin.module.dsl.single

internal class ApplicationLicensingModule {
    val module = module {
        single<LicenseServerConfig> {
            LicenseServerConfig.Default
        }

        single<Kg2LicenseKeyDecoder> {
            Kg2LicenseKeyDecoder(
                signatureVerifier = get(),
            )
        }

        single<LicenseEntitlementProofVerifier> {
            LicenseEntitlementProofVerifier(
                signatureVerifier = get(),
                json = get(),
            )
        }

        single<LicenseRepository> {
            LicenseRepositoryImpl(
                httpClient = get(qualifier = named("curl")),
                config = get(),
                cryptoGenerator = get(),
                proofVerifier = get(),
            )
        }

        single<GetVaultSessionLicensePremiumImpl>() bind GetLicensePremium::class

        single<GetCachePremiumImpl>() bind GetCachePremium::class

        single<PutCachePremiumImpl>() bind PutCachePremium::class

        single<GetCacheLicenseExpiryImpl>() bind GetCacheLicenseExpiry::class

        single<PutCacheLicenseExpiryImpl>() bind PutCacheLicenseExpiry::class

        single<GetDebugPremiumImpl>() bind GetDebugPremium::class

        single<PutDebugPremiumImpl>() bind PutDebugPremium::class

        single<LicenseServiceImpl>() bind LicenseService::class
    }
}
