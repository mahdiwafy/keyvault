package com.mahdiwafy.keyvault.common.usecase

import com.mahdiwafy.keyvault.common.model.UnlockAvailability
import kotlinx.coroutines.flow.Flow

interface GetUnlockAvailability : () -> Flow<UnlockAvailability>
