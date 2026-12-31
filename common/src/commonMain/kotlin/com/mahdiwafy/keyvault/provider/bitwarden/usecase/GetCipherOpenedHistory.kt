package com.mahdiwafy.keyvault.provider.bitwarden.usecase

import com.mahdiwafy.keyvault.android.downloader.journal.CipherHistoryOpenedRepository
import com.mahdiwafy.keyvault.common.model.CipherOpenedHistoryMode
import com.mahdiwafy.keyvault.common.model.DCipherOpenedHistory
import com.mahdiwafy.keyvault.common.usecase.GetCipherOpenedHistory
import kotlinx.coroutines.flow.Flow

class GetCipherOpenedHistoryImpl(
    private val cipherHistoryOpenedRepository: CipherHistoryOpenedRepository,
) : GetCipherOpenedHistory {
    override fun invoke(
        mode: CipherOpenedHistoryMode,
    ): Flow<List<DCipherOpenedHistory>> = when (mode) {
        is CipherOpenedHistoryMode.Recent -> cipherHistoryOpenedRepository.getRecent()
        is CipherOpenedHistoryMode.Popular -> cipherHistoryOpenedRepository.getPopular()
    }
}
