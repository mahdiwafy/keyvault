package com.mahdiwafy.keyvault.feature.home.settings.notifications

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import com.mahdiwafy.keyvault.feature.home.settings.Setting
import com.mahdiwafy.keyvault.feature.home.settings.SettingPaneContent
import com.mahdiwafy.keyvault.feature.home.settings.SettingPaneItem
import com.mahdiwafy.keyvault.res.Res
import com.mahdiwafy.keyvault.res.*
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import org.jetbrains.compose.resources.stringResource

@Composable
fun NotificationsSettingsScreen() {
    val items = rememberSettingsNotificationItems()
    SettingPaneContent(
        title = stringResource(Res.string.settings_notifications_header_title),
        items = items,
    )
}

@Composable
fun rememberSettingsNotificationItems(
): ImmutableList<SettingPaneItem> {
    return remember {
        persistentListOf(
            SettingPaneItem.Item(Setting.PERMISSION_CAMERA),
            SettingPaneItem.Item(Setting.PERMISSION_POST_NOTIFICATION),
        )
    }
}
