package com.mahdiwafy.keyvault.common.model

sealed interface GpgUsageHistoryMode {
    data object Recent : GpgUsageHistoryMode

    data class Cipher(
        val cipherId: String,
    ) : GpgUsageHistoryMode
}
