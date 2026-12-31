package com.mahdiwafy.keyvault.feature.home.settings.ssh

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
fun SshSettingsScreen() {
    val items = rememberSettingsSshItems()
    SettingPaneContent(
        title = stringResource(Res.string.agent_title, stringResource(Res.string.protocol_ssh)),
        items = items,
    )
}

@Composable
fun rememberSettingsSshItems(
): ImmutableList<SettingPaneItem> {
    return remember {
        persistentListOf(
            SettingPaneItem.Group(
                key = "ssh_agent.control_panel",
                list = persistentListOf(
                    SettingPaneItem.Item(Setting.SSH_AGENT),
                    SettingPaneItem.Item(Setting.SSH_AGENT_SETUP),
                ),
            ),
            SettingPaneItem.Group(
                key = "ssh_agent.help",
                list = persistentListOf(
                    SettingPaneItem.Item(Setting.SSH_AGENT_LOCAL_STORAGE_INFO),
                ),
            ),
            SettingPaneItem.Group(
                key = "ssh_agent.settings",
                list = persistentListOf(
                    SettingPaneItem.Item(Setting.SSH_AGENT_APPROVAL_WINDOW),
                    SettingPaneItem.Item(Setting.SSH_AGENT_APPROVAL_TIMEOUT),
                    SettingPaneItem.Item(Setting.SSH_AGENT_APPROVAL_CACHE_POLICY),
                    SettingPaneItem.Item(Setting.SSH_AGENT_DISPLAY_KEY_NAMES),
                    SettingPaneItem.Item(Setting.SSH_AGENT_BOOKMARKS_CONFIG),
                    SettingPaneItem.Item(Setting.SSH_AGENT_FILTERS),
                ),
            ),
            SettingPaneItem.Group(
                key = "ssh_agent.launch_at_login",
                list = persistentListOf(
                    SettingPaneItem.Item(Setting.LAUNCH_AT_LOGIN),
                ),
            ),
            SettingPaneItem.Group(
                key = "ssh_agent.history",
                list = persistentListOf(
                    SettingPaneItem.Item(Setting.SSH_AGENT_HISTORY),
                ),
            ),
        )
    }
}
