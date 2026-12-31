package com.mahdiwafy.keyvault.wear.feature.settings.other

import androidx.compose.runtime.Composable
import com.mahdiwafy.keyvault.feature.home.settings.Setting
import com.mahdiwafy.keyvault.feature.home.settings.SettingPaneItem
import com.mahdiwafy.keyvault.feature.home.settings.other.rememberSettingsOtherItems
import com.mahdiwafy.keyvault.res.Res
import com.mahdiwafy.keyvault.res.settings_other_header_title
import com.mahdiwafy.keyvault.wear.feature.settings.WearSettingsPaneScaffold
import org.jetbrains.compose.resources.stringResource

@Composable
fun WearSettingsOtherScreen() {
    val items = listOf(
        SettingPaneItem.Item(Setting.PERMISSION_LOCAL_NETWORK),
    ) + rememberSettingsOtherItems()
    WearSettingsPaneScaffold(
        title = stringResource(Res.string.settings_other_header_title),
        items = items,
    )
}
