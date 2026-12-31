package com.mahdiwafy.keyvault.common.usecase

import kotlinx.coroutines.flow.Flow
import kotlin.time.Duration

interface GetBiometricTimeoutVariants : () -> Flow<List<Duration>>
