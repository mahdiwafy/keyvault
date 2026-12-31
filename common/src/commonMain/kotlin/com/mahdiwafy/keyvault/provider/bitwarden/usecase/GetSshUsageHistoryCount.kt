package com.mahdiwafy.keyvault.provider.bitwarden.usecase

import com.mahdiwafy.keyvault.android.downloader.journal.SshUsageHistoryRepository
import com.mahdiwafy.keyvault.common.usecase.GetSshUsageHistoryCount
import kotlinx.coroutines.flow.Flow

class GetSshUsageHistoryCountImpl(
    private val sshUsageHistoryRepository: SshUsageHistoryRepository,
) : GetSshUsageHistoryCount {
    override fun invoke(): Flow<Long> = sshUsageHistoryRepository.getCount()
}
