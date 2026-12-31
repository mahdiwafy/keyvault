package com.mahdiwafy.keyvault.android.downloader.receiver

import android.content.BroadcastReceiver
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import com.mahdiwafy.keyvault.common.io.launchIn
import com.mahdiwafy.keyvault.common.model.RemoveAttachmentRequest
import com.mahdiwafy.keyvault.common.usecase.RemoveAttachment
import com.mahdiwafy.keyvault.common.usecase.WindowCoroutineScope
import com.mahdiwafy.keyvault.di.keyvaultKoin

class AttachmentDownloadActionReceiver : BroadcastReceiver() {
    companion object {
        const val ACTION_ATTACHMENT_DOWNLOAD_CANCEL = ".ACTION_ATTACHMENT_DOWNLOAD_CANCEL"

        const val KEY_DOWNLOAD_ID = "download_id"

        fun cancel(
            context: Context,
            downloadId: String,
        ): Intent = intent(
            context = context,
            suffix = ACTION_ATTACHMENT_DOWNLOAD_CANCEL,
        ) {
            putExtra(KEY_DOWNLOAD_ID, downloadId)
        }

        fun intent(
            context: Context,
            suffix: String,
            builder: Intent.() -> Unit = {},
        ): Intent {
            val action = kotlin.run {
                val packageName = context.packageName
                "$packageName$suffix"
            }
            return Intent(action).apply {
                component = ComponentName(context, AttachmentDownloadActionReceiver::class.java)
                builder()
            }
        }
    }

    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action
            ?: return
        val koin = (context ).keyvaultKoin()
        when {
            action.endsWith(ACTION_ATTACHMENT_DOWNLOAD_CANCEL) -> {
                val downloadId = intent.extras?.getString(KEY_DOWNLOAD_ID)
                    ?: return
                val windowCoroutineScope: WindowCoroutineScope by lazy { koin.get() }
                val removeIo = kotlin.run {
                    val request = RemoveAttachmentRequest.ByDownloadId(
                        downloadId = downloadId,
                    )
                    val removeAttachment: RemoveAttachment by lazy { koin.get() }
                    removeAttachment(listOf(request))
                }
                removeIo.launchIn(windowCoroutineScope)
            }
        }
    }
}
