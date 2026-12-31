package com.mahdiwafy.keyvault.copy

import android.app.ActivityManager
import android.app.Application
import androidx.core.content.getSystemService
import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.io.ioEffect
import com.mahdiwafy.keyvault.common.usecase.ClearData
import kotlinx.coroutines.Dispatchers

class ClearDataAndroid(
    private val application: Application,
) : ClearData {

    override fun invoke(): IO<Unit> = ioEffect(Dispatchers.Main) {
        application.getSystemService<ActivityManager>()
            ?.clearApplicationUserData()
    }
}
