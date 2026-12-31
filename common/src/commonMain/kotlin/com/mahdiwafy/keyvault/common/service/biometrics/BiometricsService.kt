package com.mahdiwafy.keyvault.common.service.biometrics

interface BiometricsService {
    fun isSupported(): Boolean

    suspend fun confirm(): Boolean
}
