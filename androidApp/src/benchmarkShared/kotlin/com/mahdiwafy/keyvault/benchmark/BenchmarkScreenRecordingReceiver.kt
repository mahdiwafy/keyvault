package com.mahdiwafy.keyvault.benchmark

import android.app.Activity
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import com.mahdiwafy.keyvault.Main
import com.mahdiwafy.keyvault.common.io.bind
import com.mahdiwafy.keyvault.common.model.AllowScreenshots
import com.mahdiwafy.keyvault.common.usecase.GetAllowScreenshots
import com.mahdiwafy.keyvault.common.usecase.PutAllowScreenshots
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout

class BenchmarkScreenRecordingReceiver : BroadcastReceiver() {
    private companion object {
        const val ACTION_ENABLE_SCREEN_RECORDING =
            "com.mahdiwafy.keyvault.benchmark.ENABLE_SCREEN_RECORDING"

        const val TAG = "BenchmarkScreenCapture"

        const val PREFERENCE_TIMEOUT_MS = 10_000L
    }

    override fun onReceive(
        context: Context,
        intent: Intent,
    ) {
        if (intent.action != ACTION_ENABLE_SCREEN_RECORDING) {
            resultCode = Activity.RESULT_CANCELED
            resultData = "Unsupported action '${intent.action}'."
            return
        }

        val pendingResult = goAsync()
        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            runCatching {
                val koin = (context.applicationContext as Main).koin
                koin.get<PutAllowScreenshots>()(AllowScreenshots.LIMITED).bind()
                withTimeout(PREFERENCE_TIMEOUT_MS) {
                    koin.get<GetAllowScreenshots>()()
                        .first { value -> value == AllowScreenshots.LIMITED }
                }
            }.onSuccess { value ->
                pendingResult.resultCode = Activity.RESULT_OK
                pendingResult.resultData = value.key
            }.onFailure { error ->
                Log.e(TAG, "Could not enable screen recording for benchmarks.", error)
                pendingResult.resultCode = Activity.RESULT_CANCELED
                pendingResult.resultData = "${error::class.simpleName}:${error.message}"
            }
            pendingResult.finish()
        }
    }
}
