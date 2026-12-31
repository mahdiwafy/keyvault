package com.mahdiwafy.keyvault.provider.bitwarden.usecase

import com.mahdiwafy.keyvault.android.downloader.journal.CliAgentUsageHistoryRepository
import com.mahdiwafy.keyvault.android.downloader.journal.GpgUsageHistoryRepository
import com.mahdiwafy.keyvault.android.downloader.journal.SshUsageHistoryRepository
import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.io.bind
import com.mahdiwafy.keyvault.common.io.ioEffect
import com.mahdiwafy.keyvault.common.usecase.RemoveAgentHistoryOlderThan
import kotlin.time.Instant

class RemoveAgentHistoryOlderThanImpl(
    private val sshUsageHistoryRepository: SshUsageHistoryRepository,
    private val gpgUsageHistoryRepository: GpgUsageHistoryRepository,
    private val cliAgentUsageHistoryRepository: CliAgentUsageHistoryRepository,
) : RemoveAgentHistoryOlderThan {
    override fun invoke(cutoff: Instant): IO<Unit> = ioEffect {
        sshUsageHistoryRepository.removeOlderThan(cutoff).bind()
        gpgUsageHistoryRepository.removeOlderThan(cutoff).bind()
        cliAgentUsageHistoryRepository.removeOlderThan(cutoff).bind()
    }
}
