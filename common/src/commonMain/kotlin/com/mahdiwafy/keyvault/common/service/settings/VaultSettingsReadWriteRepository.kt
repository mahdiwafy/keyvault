package com.mahdiwafy.keyvault.common.service.settings

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.model.NetworkProxyConfig
import com.mahdiwafy.keyvault.common.service.settings.entity.LocalClaimedLicenseStateEntity
import com.mahdiwafy.keyvault.common.service.settings.entity.LocalLicenseClaimFailureEntity
import com.mahdiwafy.keyvault.common.service.settings.entity.LocalRedeemedLicenseStateEntity

interface VaultSettingsReadWriteRepository : VaultSettingsReadRepository {
    fun setHibpApiToken(
        token: String?,
    ): IO<Unit>

    fun setRedeemedLicenseState(
        state: LocalRedeemedLicenseStateEntity?,
    ): IO<Unit>

    fun setClaimedLicenseState(
        state: LocalClaimedLicenseStateEntity?,
    ): IO<Unit>

    fun setClaimedLicenseAttemptFailure(
        state: LocalLicenseClaimFailureEntity?,
    ): IO<Unit>

    fun setNetworkProxy(
        config: NetworkProxyConfig,
    ): IO<Unit>
}
