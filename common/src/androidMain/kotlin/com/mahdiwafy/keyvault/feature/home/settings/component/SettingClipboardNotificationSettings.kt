package com.mahdiwafy.keyvault.feature.home.settings.component

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.EditNotifications
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.platform.LocalContext
import com.mahdiwafy.keyvault.android.clipboard.KeyVaultClipboardService
import com.mahdiwafy.keyvault.android.util.launchNotificationChannelSettingsOrThrow
import com.mahdiwafy.keyvault.common.R
import com.mahdiwafy.keyvault.common.model.ToastMessage
import com.mahdiwafy.keyvault.common.service.clipboard.ClipboardService
import com.mahdiwafy.keyvault.common.usecase.ShowMessage
import com.mahdiwafy.keyvault.feature.home.settings.KgAction
import com.mahdiwafy.keyvault.feature.home.settings.LocalSettingPaneComponents
import com.mahdiwafy.keyvault.platform.CurrentPlatform
import com.mahdiwafy.keyvault.platform.util.hasWatch
import com.mahdiwafy.keyvault.res.*
import com.mahdiwafy.keyvault.res.Res
import com.mahdiwafy.keyvault.ui.icons.ChevronIcon
import kotlinx.coroutines.flow.flowOf
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.koinInject
import org.koin.core.scope.Scope

actual fun settingClipboardNotificationSettingsProvider(
    koinScope: Scope,
): SettingComponent = settingClipboardNotificationSettingsProvider()

fun settingClipboardNotificationSettingsProvider(
): SettingComponent = run {
    if (CurrentPlatform.hasWatch()) {
        return@run flowOf(null)
    }

    val item = SettingIi {
        SettingClipboardNotificationSettings()
    }
    flowOf(item)
}

@Composable
fun SettingClipboardNotificationSettings(
) {
    val showMessage = koinInject<ShowMessage>()
    val clipboardService = koinInject<ClipboardService>()

    val updatedContext by rememberUpdatedState(LocalContext.current)
    LocalSettingPaneComponents.current.KgAction(
        icon = Icons.Outlined.EditNotifications,
        title = stringResource(Res.string.pref_item_clipboard_notification_settings_title),
        trailing = {
            ChevronIcon()
        },
        onClick = {
            // Make sure that the notification channel is created before
            // attempting to launch the notification channel settings.
            val channelId = updatedContext
                .getString(R.string.notification_clipboard_channel_id)
            KeyVaultClipboardService.createNotificationChannel(
                context = updatedContext,
                clipboardService = clipboardService,
            )

            try {
                updatedContext.launchNotificationChannelSettingsOrThrow(channelId)
            } catch (e: Exception) {
                val msg = ToastMessage(
                    type = ToastMessage.Type.ERROR,
                    title = "Failed to launch the Settings app",
                    text = e.message,
                )
                showMessage.copy(msg)
            }
        },
    )
}
