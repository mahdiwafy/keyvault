package com.mahdiwafy.keyvault.feature.home.settings.behavior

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
fun BehaviorSettingsScreen() {
    val items = rememberSettingsBehaviorItems()
    SettingPaneContent(
        title = stringResource(Res.string.settings_behavior_header_title),
        items = items,
    )
}

@Composable
fun rememberSettingsBehaviorItems(
): ImmutableList<SettingPaneItem> {
    return remember {
        persistentListOf(
            SettingPaneItem.Group(
                key = "startup",
                list = persistentListOf(
                    SettingPaneItem.Item(Setting.LAUNCH_AT_LOGIN),
                    SettingPaneItem.Item(Setting.START_IN_BACKGROUND),
                ),
            ),
            SettingPaneItem.Group(
                key = "window",
                list = persistentListOf(
                    SettingPaneItem.Item(Setting.MINIMIZE_ON_COPY),
                    SettingPaneItem.Item(Setting.CLOSE_TO_TRAY),
                ),
            ),
            SettingPaneItem.Group(
                key = "experience",
                list = persistentListOf(
                    SettingPaneItem.Item(Setting.USE_EXTERNAL_BROWSER),
                    SettingPaneItem.Item(Setting.KEEP_SCREEN_ON),
                ),
            ),
            SettingPaneItem.Group(
                key = "input",
                list = persistentListOf(
                    SettingPaneItem.Item(Setting.KEYBOARD_SHORTCUTS),
                    SettingPaneItem.Item(Setting.AUTOTYPE_SPEED),
                ),
            ),
        )
    }
}
