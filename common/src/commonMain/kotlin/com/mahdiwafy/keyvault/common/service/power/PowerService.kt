package com.mahdiwafy.keyvault.common.service.power

import com.mahdiwafy.keyvault.common.model.Screen
import kotlinx.coroutines.flow.Flow

interface PowerService {
    fun getScreenState(): Flow<Screen>
}
