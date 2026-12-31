package com.mahdiwafy.keyvault.common.usecase

fun interface YubiKeyUnlockAvailability {
    fun isSupported(): Boolean
}
