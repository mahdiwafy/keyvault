package com.mahdiwafy.keyvault.common.usecase

import com.mahdiwafy.keyvault.common.model.BiometricStatus
import kotlinx.coroutines.flow.Flow

interface BiometricStatusUseCase : () -> Flow<BiometricStatus>
