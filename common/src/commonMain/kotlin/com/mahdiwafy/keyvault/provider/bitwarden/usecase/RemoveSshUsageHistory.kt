package com.mahdiwafy.keyvault.provider.bitwarden.usecase

import com.mahdiwafy.keyvault.android.downloader.journal.SshUsageHistoryRepository
import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.usecase.RemoveSshUsageHistory

class RemoveSshUsageHistoryImpl(
    private val sshUsageHistoryRepository: SshUsageHistoryRepository,
) : RemoveSshUsageHistory {
    override fun invoke(): IO<Unit> = sshUsageHistoryRepository.removeAll()
}
