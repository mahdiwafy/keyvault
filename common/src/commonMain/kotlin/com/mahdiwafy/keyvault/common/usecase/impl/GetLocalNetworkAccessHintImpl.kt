package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.service.backup.BackupConfig
import com.mahdiwafy.keyvault.common.service.backup.BackupConfigRepository
import com.mahdiwafy.keyvault.common.usecase.GetLocalNetworkAccessHint
import com.mahdiwafy.keyvault.common.usecase.mayAccessLocalNetwork
import com.mahdiwafy.keyvault.core.store.bitwarden.ServiceToken
import com.mahdiwafy.keyvault.provider.bitwarden.repository.ServiceTokenRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged

class GetLocalNetworkAccessHintImpl(
    private val tokensFlow: Flow<List<ServiceToken>>,
    private val backupConfigFlow: Flow<BackupConfig>,
) : GetLocalNetworkAccessHint {
    constructor(
        tokenRepository: ServiceTokenRepository,
        backupConfigRepository: BackupConfigRepository,
    ) : this(
        tokensFlow = tokenRepository.get(),
        backupConfigFlow = backupConfigRepository.getConfig(),
    )

    override fun invoke(): Flow<Boolean> = combine(
        tokensFlow,
        backupConfigFlow,
    ) { tokens, backupConfig ->
        tokens.any(ServiceToken::mayAccessLocalNetwork) ||
                backupConfig.mayAccessLocalNetwork()
    }.distinctUntilChanged()
}
