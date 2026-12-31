package com.mahdiwafy.keyvault.provider.bitwarden.usecase

import com.mahdiwafy.keyvault.android.downloader.journal.CipherHistoryOpenedRepository
import com.mahdiwafy.keyvault.common.usecase.GetCipherOpenedCount
import kotlinx.coroutines.flow.Flow

class GetCipherOpenedCountImpl(
    private val cipherHistoryOpenedRepository: CipherHistoryOpenedRepository,
) : GetCipherOpenedCount {
    override fun invoke(
    ): Flow<Long> = cipherHistoryOpenedRepository.getCount()
}
