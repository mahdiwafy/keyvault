package com.mahdiwafy.keyvault.wear.feature.settings.security

import androidx.compose.runtime.Composable
import com.mahdiwafy.keyvault.feature.home.settings.security.rememberSettingsSecurityItems
import com.mahdiwafy.keyvault.res.Res
import com.mahdiwafy.keyvault.res.settings_security_header_title
import com.mahdiwafy.keyvault.wear.feature.settings.WearSettingsPaneScaffold
import org.jetbrains.compose.resources.stringResource

@Composable
fun WearSettingsSecurityScreen() {
    val items = rememberSettingsSecurityItems()
    WearSettingsPaneScaffold(
        title = stringResource(Res.string.settings_security_header_title),
        items = items,
    )
}
