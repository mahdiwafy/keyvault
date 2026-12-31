package com.mahdiwafy.keyvault.wear.feature.settings.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import com.mahdiwafy.keyvault.feature.home.settings.behavior.rememberSettingsBehaviorItems
import com.mahdiwafy.keyvault.feature.home.settings.display.rememberSettingsUiItems
import com.mahdiwafy.keyvault.res.Res
import com.mahdiwafy.keyvault.res.settings_appearance_header_title
import com.mahdiwafy.keyvault.wear.feature.settings.WearSettingsPaneScaffold
import org.jetbrains.compose.resources.stringResource

@Composable
fun WearSettingsUiScreen() {
    val uiItems = rememberSettingsUiItems()
    // A watch has no Behavior category, so its options stay here.
    val behaviorItems = rememberSettingsBehaviorItems()
    val items = remember(uiItems, behaviorItems) {
        uiItems + behaviorItems
    }
    WearSettingsPaneScaffold(
        title = stringResource(Res.string.settings_appearance_header_title),
        items = items,
    )
}
