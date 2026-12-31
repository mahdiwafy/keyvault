package com.mahdiwafy.keyvault.copy

import com.mahdiwafy.keyvault.common.model.Screen
import com.mahdiwafy.keyvault.common.service.power.PowerService
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

object PowerServiceIos : PowerService {
    override fun getScreenState(): Flow<Screen> = flowOf(Screen.On)
}
