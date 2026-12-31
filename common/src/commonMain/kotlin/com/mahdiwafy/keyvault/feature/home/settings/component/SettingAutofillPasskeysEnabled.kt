package com.mahdiwafy.keyvault.feature.home.settings.component

import androidx.compose.runtime.Composable
import com.mahdiwafy.keyvault.common.io.launchIn
import com.mahdiwafy.keyvault.common.usecase.GetAutofillPasskeysEnabled
import com.mahdiwafy.keyvault.common.usecase.PutAutofillPasskeysEnabled
import com.mahdiwafy.keyvault.common.usecase.WindowCoroutineScope
import com.mahdiwafy.keyvault.feature.home.settings.KgSwitch
import com.mahdiwafy.keyvault.feature.home.settings.LocalSettingPaneComponents
import com.mahdiwafy.keyvault.res.*
import com.mahdiwafy.keyvault.res.Res
import kotlinx.coroutines.flow.map
import org.jetbrains.compose.resources.stringResource
import org.koin.core.scope.Scope

fun settingAutofillPasskeysEnabledProvider(
    koinScope: Scope,
) = settingAutofillPasskeysEnabledProvider(
    getAutofillPasskeysEnabled = koinScope.get(),
    putAutofillPasskeysEnabled = koinScope.get(),
    windowCoroutineScope = koinScope.get(),
)

fun settingAutofillPasskeysEnabledProvider(
    getAutofillPasskeysEnabled: GetAutofillPasskeysEnabled,
    putAutofillPasskeysEnabled: PutAutofillPasskeysEnabled,
    windowCoroutineScope: WindowCoroutineScope,
): SettingComponent = getAutofillPasskeysEnabled().map { passkeysEnabled ->
    val onCheckedChange = { shouldPasskeysEnabled: Boolean ->
        putAutofillPasskeysEnabled(shouldPasskeysEnabled)
            .launchIn(windowCoroutineScope)
        Unit
    }

    SettingIi(
        search = SettingIi.Search(
            group = "autofill",
            tokens = listOf(
                "autofill",
                "passkeys",
                "enable",
            ),
        ),
    ) {
        SettingAutofillPasskeysEnabled(
            checked = passkeysEnabled,
            onCheckedChange = onCheckedChange,
        )
    }
}

@Composable
private fun SettingAutofillPasskeysEnabled(
    checked: Boolean,
    onCheckedChange: ((Boolean) -> Unit)?,
) {
    LocalSettingPaneComponents.current.KgSwitch(
        icon = null,
        title = stringResource(Res.string.pref_item_autofill_passkeys_enabled_title),
        text = stringResource(Res.string.pref_item_autofill_passkeys_enabled_text),
        checked = checked,
        onCheckedChange = onCheckedChange,
    )
}
