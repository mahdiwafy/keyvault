package com.mahdiwafy.keyvault.copy

import android.app.Application
import com.mahdiwafy.keyvault.android.util.screenFlow
import com.mahdiwafy.keyvault.common.service.power.PowerService
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.shareIn

class PowerServiceAndroid(
    private val application: Application,
) : PowerService {
    private val sharedFlow = screenFlow(application)
        .shareIn(GlobalScope, SharingStarted.WhileSubscribed(5000L), replay = 1)

    override fun getScreenState() = sharedFlow
}
