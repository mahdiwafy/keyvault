package com.mahdiwafy.keyvault.feature.home.vault.util

import com.mahdiwafy.keyvault.common.model.RefreshGpgPublicKeysResult
import com.mahdiwafy.keyvault.common.model.ToastMessage
import com.mahdiwafy.keyvault.res.Res
import com.mahdiwafy.keyvault.res.gpg_keyserver_refresh_failed_title
import com.mahdiwafy.keyvault.res.gpg_keyserver_refresh_not_found_title
import com.mahdiwafy.keyvault.res.gpg_keyserver_refresh_skipped_title
import com.mahdiwafy.keyvault.res.gpg_keyserver_refresh_success_title
import org.jetbrains.compose.resources.StringResource

internal data class GpgKeyserverRefreshFeedback(
    val title: StringResource,
    val type: ToastMessage.Type,
)

internal fun RefreshGpgPublicKeysResult.toFeedback(): GpgKeyserverRefreshFeedback = when {
    failed > 0 -> GpgKeyserverRefreshFeedback(
        Res.string.gpg_keyserver_refresh_failed_title,
        ToastMessage.Type.ERROR,
    )
    refreshed > 0 -> GpgKeyserverRefreshFeedback(
        Res.string.gpg_keyserver_refresh_success_title,
        ToastMessage.Type.SUCCESS,
    )
    notFound > 0 -> GpgKeyserverRefreshFeedback(
        Res.string.gpg_keyserver_refresh_not_found_title,
        ToastMessage.Type.INFO,
    )
    else -> GpgKeyserverRefreshFeedback(
        Res.string.gpg_keyserver_refresh_skipped_title,
        ToastMessage.Type.INFO,
    )
}
