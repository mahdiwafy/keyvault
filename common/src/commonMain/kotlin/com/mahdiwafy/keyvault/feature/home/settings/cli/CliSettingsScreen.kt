package com.mahdiwafy.keyvault.feature.home.settings.cli

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import com.mahdiwafy.keyvault.feature.home.settings.Setting
import com.mahdiwafy.keyvault.feature.home.settings.SettingPaneContent
import com.mahdiwafy.keyvault.feature.home.settings.SettingPaneItem
import com.mahdiwafy.keyvault.res.Res
import com.mahdiwafy.keyvault.res.cli_title
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import org.jetbrains.compose.resources.stringResource

@Composable
fun CliSettingsScreen() {
    val items = rememberSettingsCliItems()
    SettingPaneContent(
        title = stringResource(Res.string.cli_title),
        items = items,
    )
}

@Composable
fun rememberSettingsCliItems(
): ImmutableList<SettingPaneItem> {
    return remember {
        persistentListOf(
            SettingPaneItem.Group(
                key = "cli.control_panel",
                list = persistentListOf(
                    SettingPaneItem.Item(Setting.CLI),
                    SettingPaneItem.Item(Setting.CLI_APPROVAL_WINDOW),
                    SettingPaneItem.Item(Setting.CLI_APPROVAL_TIMEOUT),
                ),
            ),
            SettingPaneItem.Group(
                key = "cli.setup",
                list = persistentListOf(
                    SettingPaneItem.Item(Setting.CLI_SETUP),
                ),
            ),
            SettingPaneItem.Group(
                key = "cli.launch_at_login",
                list = persistentListOf(
                    SettingPaneItem.Item(Setting.LAUNCH_AT_LOGIN),
                ),
            ),
            SettingPaneItem.Group(
                key = "cli.history",
                list = persistentListOf(
                    SettingPaneItem.Item(Setting.CLI_HISTORY),
                ),
            ),
        )
    }
}
