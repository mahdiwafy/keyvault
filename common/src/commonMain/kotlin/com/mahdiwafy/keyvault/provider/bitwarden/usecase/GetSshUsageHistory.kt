package com.mahdiwafy.keyvault.provider.bitwarden.usecase

import com.mahdiwafy.keyvault.android.downloader.journal.SshUsageHistoryRepository
import com.mahdiwafy.keyvault.common.model.DSshUsageHistory
import com.mahdiwafy.keyvault.common.model.SshUsageHistoryMode
import com.mahdiwafy.keyvault.common.usecase.GetSshUsageHistory
import kotlinx.coroutines.flow.Flow

class GetSshUsageHistoryImpl(
    private val sshUsageHistoryRepository: SshUsageHistoryRepository,
) : GetSshUsageHistory {
    override fun invoke(
        mode: SshUsageHistoryMode,
    ): Flow<List<DSshUsageHistory>> = when (mode) {
        is SshUsageHistoryMode.Recent -> sshUsageHistoryRepository.getRecent()
        is SshUsageHistoryMode.Cipher -> sshUsageHistoryRepository.getByCipherId(mode.cipherId)
    }
}
