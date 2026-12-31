package com.mahdiwafy.keyvault.feature.home.settings.component

import androidx.compose.runtime.Composable
import com.mahdiwafy.keyvault.common.io.launchIn
import com.mahdiwafy.keyvault.common.usecase.GetAutofillKeyboardMoveToNextField
import com.mahdiwafy.keyvault.common.usecase.PutAutofillKeyboardMoveToNextField
import com.mahdiwafy.keyvault.common.usecase.WindowCoroutineScope
import com.mahdiwafy.keyvault.feature.home.settings.KgSwitch
import com.mahdiwafy.keyvault.feature.home.settings.LocalSettingPaneComponents
import com.mahdiwafy.keyvault.platform.CurrentPlatform
import com.mahdiwafy.keyvault.platform.hasAutofillKeyboard
import com.mahdiwafy.keyvault.res.*
import com.mahdiwafy.keyvault.res.Res
import kotlinx.coroutines.flow.map
import org.jetbrains.compose.resources.stringResource
import org.koin.core.scope.Scope

fun settingAutofillKeyboardMoveToNextFieldProvider(
    koinScope: Scope,
) = settingAutofillKeyboardMoveToNextFieldProvider(
    getAutofillKeyboardMoveToNextField = koinScope.get(),
    putAutofillKeyboardMoveToNextField = koinScope.get(),
    windowCoroutineScope = koinScope.get(),
)

fun settingAutofillKeyboardMoveToNextFieldProvider(
    getAutofillKeyboardMoveToNextField: GetAutofillKeyboardMoveToNextField,
    putAutofillKeyboardMoveToNextField: PutAutofillKeyboardMoveToNextField,
    windowCoroutineScope: WindowCoroutineScope,
): SettingComponent = getAutofillKeyboardMoveToNextField().map { checked ->
    // The keyboard is an Android
    // input method.
    if (!CurrentPlatform.hasAutofillKeyboard()) {
        return@map null
    }

    val onCheckedChange = { shouldBeChecked: Boolean ->
        putAutofillKeyboardMoveToNextField(shouldBeChecked)
            .launchIn(windowCoroutineScope)
        Unit
    }

    SettingIi(
        search = SettingIi.Search(
            group = "autofill",
            tokens = listOf(
                "autofill",
                "keyboard",
                "next",
                "field",
            ),
        ),
    ) {
        SettingAutofillKeyboardMoveToNextField(
            checked = checked,
            onCheckedChange = onCheckedChange,
        )
    }
}

@Composable
private fun SettingAutofillKeyboardMoveToNextField(
    checked: Boolean,
    onCheckedChange: ((Boolean) -> Unit)?,
) {
    LocalSettingPaneComponents.current.KgSwitch(
        icon = null,
        title = stringResource(Res.string.pref_item_autofill_keyboard_move_to_next_field_title),
        text = stringResource(Res.string.pref_item_autofill_keyboard_move_to_next_field_text),
        checked = checked,
        onCheckedChange = onCheckedChange,
    )
}
