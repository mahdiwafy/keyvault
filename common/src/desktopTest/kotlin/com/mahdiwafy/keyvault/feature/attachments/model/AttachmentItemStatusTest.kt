package com.mahdiwafy.keyvault.feature.attachments.model

import arrow.core.right
import com.mahdiwafy.keyvault.common.service.download.DownloadProgress
import kotlin.test.Test
import kotlin.test.assertIs

class AttachmentItemStatusTest {
    @Test
    fun `complete progress without uri maps to none`() {
        val status = AttachmentItem.Status.of(
            DownloadProgress.Complete(null.right()),
        )

        assertIs<AttachmentItem.Status.None>(status)
    }
}
