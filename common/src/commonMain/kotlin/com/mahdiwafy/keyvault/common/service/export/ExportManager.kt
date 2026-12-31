package com.mahdiwafy.keyvault.common.service.export

import com.mahdiwafy.keyvault.common.service.download.DownloadProgress
import com.mahdiwafy.keyvault.common.service.export.model.ExportRequest
import kotlinx.coroutines.flow.Flow

interface ExportManager {
    /**
     * Looks up an active export or a pending result for the platform notifier.
     * Collecting completion consumes the result. Collecting [QueueResult.flow] leaves it available.
     */
    fun getNotificationProgress(exportId: String): Flow<DownloadProgress>?

    fun cancel(exportId: String)

    class QueueResult(
        val exportId: String,
        val flow: Flow<DownloadProgress>,
    )

    suspend fun queue(
        request: ExportRequest,
    ): QueueResult
}
