package com.mahdiwafy.keyvault.di

import com.mahdiwafy.keyvault.common.service.licensekey.LicenseManager
import com.mahdiwafy.keyvault.common.service.licensekey.impl.LicenseManagerImpl
import com.mahdiwafy.keyvault.common.service.licensekey.impl.LicenseSyncer
import com.mahdiwafy.keyvault.common.usecase.GetClaimedLicenseEntitlement
import com.mahdiwafy.keyvault.common.usecase.GetLicenseEntitlement
import com.mahdiwafy.keyvault.common.usecase.GetLicensePremium
import com.mahdiwafy.keyvault.common.usecase.RedeemLicenseKey
import com.mahdiwafy.keyvault.common.usecase.RefreshLicense
import com.mahdiwafy.keyvault.common.usecase.RemoveLicense
import com.mahdiwafy.keyvault.common.usecase.SyncLicense
import com.mahdiwafy.keyvault.common.usecase.impl.GetClaimedLicenseEntitlementImpl
import com.mahdiwafy.keyvault.common.usecase.impl.GetLicenseEntitlementImpl
import com.mahdiwafy.keyvault.common.usecase.impl.GetLicensePremiumImpl
import com.mahdiwafy.keyvault.common.usecase.impl.RedeemLicenseKeyImpl
import com.mahdiwafy.keyvault.common.usecase.impl.RefreshLicenseImpl
import com.mahdiwafy.keyvault.common.usecase.impl.RemoveLicenseImpl
import com.mahdiwafy.keyvault.common.usecase.impl.SyncLicenseImpl
import org.koin.dsl.bind
import org.koin.dsl.module
import org.koin.plugin.module.dsl.scoped

internal class VaultLicensingModule {
    val module = module {
        scope<VaultSessionScope> {
            scoped<LicenseManagerImpl> {
                LicenseManagerImpl(
                    licenseRepository = get(),
                    decoder = get(),
                    vaultSettingsReadWriteRepository = get(),
                )
            } bind LicenseManager::class

            scoped<LicenseSyncer> {
                LicenseSyncer(
                    licenseManager = get(),
                    refreshLicense = get(),
                    putCacheLicenseExpiry = get(),
                    licenseClaimSource = getOrNull(),
                )
            }

            scoped<GetLicenseEntitlementImpl>() bind GetLicenseEntitlement::class

            scoped<GetLicensePremiumImpl>() bind GetLicensePremium::class

            scoped<GetClaimedLicenseEntitlementImpl>() bind GetClaimedLicenseEntitlement::class

            scoped<RedeemLicenseKeyImpl>() bind RedeemLicenseKey::class

            scoped<RefreshLicenseImpl>() bind RefreshLicense::class

            scoped<SyncLicense> {
                SyncLicenseImpl(
                    licenseManager = get(),
                    licenseClaimSource = getOrNull(),
                )
            }

            scoped<RemoveLicenseImpl>() bind RemoveLicense::class
        }
    }
}
