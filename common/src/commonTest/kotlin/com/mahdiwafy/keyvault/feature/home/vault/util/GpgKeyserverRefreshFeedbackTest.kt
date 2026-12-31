package com.mahdiwafy.keyvault.feature.home.vault.util

import com.mahdiwafy.keyvault.common.model.RefreshGpgPublicKeysResult
import com.mahdiwafy.keyvault.common.model.ToastMessage
import com.mahdiwafy.keyvault.res.Res
import com.mahdiwafy.keyvault.res.gpg_keyserver_refresh_failed_title
import kotlin.test.Test
import kotlin.test.assertEquals

class GpgKeyserverRefreshFeedbackTest {
    @Test
    fun `failed refresh is not reported as not found or success`() {
        for (refreshed in listOf(0, 1)) {
            val feedback = RefreshGpgPublicKeysResult(refreshed, 0, 0, 1).toFeedback()
            assertEquals(Res.string.gpg_keyserver_refresh_failed_title, feedback.title)
            assertEquals(ToastMessage.Type.ERROR, feedback.type)
        }
    }
}
