package com.mahdiwafy.keyvault.wear.feature.settings.autofill

import androidx.compose.runtime.Composable
import com.mahdiwafy.keyvault.feature.home.settings.autofill.rememberSettingsAutofillItems
import com.mahdiwafy.keyvault.res.Res
import com.mahdiwafy.keyvault.res.settings_autofill_header_title
import com.mahdiwafy.keyvault.wear.feature.settings.WearSettingsPaneScaffold
import org.jetbrains.compose.resources.stringResource

@Composable
fun WearSettingsAutofillScreen() {
    val items = rememberSettingsAutofillItems()
    WearSettingsPaneScaffold(
        title = stringResource(Res.string.settings_autofill_header_title),
        items = items,
    )
}
