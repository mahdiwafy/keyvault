package com.mahdiwafy.keyvault.feature.auth.companion

internal class CompanionAuthSessionUnavailableException : IllegalStateException(
    "Companion auth request is no longer active. Please start again.",
)
