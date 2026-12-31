package com.mahdiwafy.keyvault.common.service.download.scheduler

fun interface DownloadBackgroundScheduler {
    suspend fun enqueue(downloadId: String)

    fun cancel(downloadId: String) = Unit
}
