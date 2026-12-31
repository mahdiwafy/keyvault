package com.mahdiwafy.keyvault.common.model

sealed interface CipherOpenedHistoryMode {
    data object Recent : CipherOpenedHistoryMode
    data object Popular : CipherOpenedHistoryMode
}
