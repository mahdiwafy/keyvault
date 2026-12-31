package com.mahdiwafy.keyvault.common.usecase

fun interface Fido2UnlockAvailability {
    fun isSupported(): Boolean
}
