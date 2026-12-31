package com.mahdiwafy.keyvault.feature.home.settings.component

import androidx.compose.runtime.Composable
import com.mahdiwafy.keyvault.common.io.launchIn
import com.mahdiwafy.keyvault.common.usecase.GetAutofillInlineSuggestions
import com.mahdiwafy.keyvault.common.usecase.PutAutofillInlineSuggestions
import com.mahdiwafy.keyvault.common.usecase.WindowCoroutineScope
import com.mahdiwafy.keyvault.feature.home.settings.KgSwitch
import com.mahdiwafy.keyvault.feature.home.settings.LocalSettingPaneComponents
import com.mahdiwafy.keyvault.platform.CurrentPlatform
import com.mahdiwafy.keyvault.platform.hasAutofillInlineSuggestions
import com.mahdiwafy.keyvault.res.*
import com.mahdiwafy.keyvault.res.Res
import kotlinx.coroutines.flow.map
import org.jetbrains.compose.resources.stringResource
import org.koin.core.scope.Scope

fun settingAutofillInlineSuggestionsProvider(
    koinScope: Scope,
) = settingAutofillInlineSuggestionsProvider(
    getAutofillInlineSuggestions = koinScope.get(),
    putAutofillInlineSuggestions = koinScope.get(),
    windowCoroutineScope = koinScope.get(),
)

fun settingAutofillInlineSuggestionsProvider(
    getAutofillInlineSuggestions: GetAutofillInlineSuggestions,
    putAutofillInlineSuggestions: PutAutofillInlineSuggestions,
    windowCoroutineScope: WindowCoroutineScope,
): SettingComponent = getAutofillInlineSuggestions().map { inlineSuggestions ->
    // Hide inline suggestions option if
    // it is not supported by the platform.
    if (!CurrentPlatform.hasAutofillInlineSuggestions()) {
        return@map null
    }

    val onCheckedChange = { shouldInlineSuggestions: Boolean ->
        putAutofillInlineSuggestions(shouldInlineSuggestions)
            .launchIn(windowCoroutineScope)
        Unit
    }

    SettingIi(
        search = SettingIi.Search(
            group = "autofill",
            tokens = listOf(
                "autofill",
                "suggestions",
            ),
        ),
    ) {
        SettingAutofillInlineSuggestions(
            checked = inlineSuggestions,
            onCheckedChange = onCheckedChange,
        )
    }
}

@Composable
private fun SettingAutofillInlineSuggestions(
    checked: Boolean,
    onCheckedChange: ((Boolean) -> Unit)?,
) {
    LocalSettingPaneComponents.current.KgSwitch(
        icon = null,
        title = stringResource(Res.string.pref_item_autofill_inline_suggestions_title),
        text = stringResource(Res.string.pref_item_autofill_inline_suggestions_text),
        checked = checked,
        onCheckedChange = onCheckedChange,
    )
}
