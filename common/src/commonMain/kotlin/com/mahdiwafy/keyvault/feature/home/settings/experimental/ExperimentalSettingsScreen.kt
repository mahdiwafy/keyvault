package com.mahdiwafy.keyvault.feature.home.settings.experimental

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
fun ExperimentalSettingsScreen() {
    val items = rememberSettingsExperimentalItems()
    SettingPaneContent(
        title = stringResource(Res.string.settings_experimental_header_title),
        items = items,
    )
}

@Composable
fun rememberSettingsExperimentalItems(
): ImmutableList<SettingPaneItem> {
    return remember {
        persistentListOf(
            SettingPaneItem.Item(Setting.WRITE_ACCESS),
        )
    }
}
