package com.mahdiwafy.keyvault.feature.navigation.backpress

data class BackPressInterceptorRegistration(
    val id: String,
    val block: () -> Unit,
)
