package com.mahdiwafy.keyvault.common.service.settings

import com.mahdiwafy.keyvault.common.model.NetworkProxyConfig
import com.mahdiwafy.keyvault.common.service.settings.entity.LocalClaimedLicenseStateEntity
import com.mahdiwafy.keyvault.common.service.settings.entity.LocalLicenseClaimFailureEntity
import com.mahdiwafy.keyvault.common.service.settings.entity.LocalRedeemedLicenseStateEntity
import kotlinx.coroutines.flow.Flow

interface VaultSettingsReadRepository {
    fun getHibpApiToken(): Flow<String?>

    fun getRedeemedLicenseState(): Flow<LocalRedeemedLicenseStateEntity?>

    fun getClaimedLicenseState(): Flow<LocalClaimedLicenseStateEntity?>

    fun getLicenseClaimFailure(): Flow<LocalLicenseClaimFailureEntity?>

    fun getNetworkProxy(): Flow<NetworkProxyConfig>
}
