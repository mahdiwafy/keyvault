package com.mahdiwafy.keyvault.feature.home.settings.environments

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import com.mahdiwafy.keyvault.feature.home.settings.Setting
import com.mahdiwafy.keyvault.feature.home.settings.SettingPaneContent
import com.mahdiwafy.keyvault.feature.home.settings.SettingPaneItem
import com.mahdiwafy.keyvault.res.Res
import com.mahdiwafy.keyvault.res.environments_title
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import org.jetbrains.compose.resources.stringResource

@Composable
fun EnvironmentsSettingsScreen() {
    val items = rememberSettingsEnvironmentsItems()
    SettingPaneContent(
        title = stringResource(Res.string.environments_title),
        items = items,
    )
}

@Composable
fun rememberSettingsEnvironmentsItems(
): ImmutableList<SettingPaneItem> {
    return remember {
        persistentListOf(
            SettingPaneItem.Group(
                key = "environments.items",
                list = persistentListOf(
                    SettingPaneItem.Item(Setting.ENVIRONMENTS_LIST),
                    SettingPaneItem.Item(Setting.ENVIRONMENTS_CREATE),
                ),
            ),
            SettingPaneItem.Group(
                key = "environments.delivery",
                list = persistentListOf(
                    SettingPaneItem.Item(Setting.ENVIRONMENTS_MOUNTS),
                    SettingPaneItem.Item(Setting.ENVIRONMENTS_MCP_SETTINGS),
                ),
            ),
            SettingPaneItem.Group(
                key = "environments.history",
                list = persistentListOf(
                    SettingPaneItem.Item(Setting.ENVIRONMENTS_HISTORY),
                ),
            ),
        )
    }
}
