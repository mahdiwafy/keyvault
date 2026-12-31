package com.mahdiwafy.keyvault.feature.navigation.keyboard

data class KeyEventInterceptorRegistration(
    val id: String,
    val block: (KeyPress) -> Boolean,
)
