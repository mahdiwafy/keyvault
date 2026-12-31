package com.mahdiwafy.keyvault.copy

import com.mahdiwafy.keyvault.common.model.BiometricStatus
import com.mahdiwafy.keyvault.common.usecase.BiometricStatusUseCase
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

object BiometricStatusUseCaseIos : BiometricStatusUseCase {
    override fun invoke(): Flow<BiometricStatus> = flowOf(BiometricStatus.Unavailable)
}
