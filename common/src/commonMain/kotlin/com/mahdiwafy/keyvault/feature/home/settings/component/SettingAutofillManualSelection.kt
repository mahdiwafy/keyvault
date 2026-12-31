package com.mahdiwafy.keyvault.feature.home.settings.component

import androidx.compose.runtime.Composable
import com.mahdiwafy.keyvault.common.io.launchIn
import com.mahdiwafy.keyvault.common.usecase.GetAutofillManualSelection
import com.mahdiwafy.keyvault.common.usecase.PutAutofillManualSelection
import com.mahdiwafy.keyvault.common.usecase.WindowCoroutineScope
import com.mahdiwafy.keyvault.feature.home.settings.KgSwitch
import com.mahdiwafy.keyvault.feature.home.settings.LocalSettingPaneComponents
import com.mahdiwafy.keyvault.res.*
import com.mahdiwafy.keyvault.res.Res
import kotlinx.coroutines.flow.map
import org.jetbrains.compose.resources.stringResource
import org.koin.core.scope.Scope

fun settingAutofillManualSelectionProvider(
    koinScope: Scope,
) = settingAutofillManualSelectionProvider(
    getAutofillManualSelection = koinScope.get(),
    putAutofillManualSelection = koinScope.get(),
    windowCoroutineScope = koinScope.get(),
)

fun settingAutofillManualSelectionProvider(
    getAutofillManualSelection: GetAutofillManualSelection,
    putAutofillManualSelection: PutAutofillManualSelection,
    windowCoroutineScope: WindowCoroutineScope,
): SettingComponent = getAutofillManualSelection().map { manualSelection ->
    val onCheckedChange = { shouldManualSelection: Boolean ->
        putAutofillManualSelection(shouldManualSelection)
            .launchIn(windowCoroutineScope)
        Unit
    }

    SettingIi(
        search = SettingIi.Search(
            group = "autofill",
            tokens = listOf(
                "autofill",
                "manual",
            ),
        ),
    ) {
        SettingAutofillManualSelection(
            checked = manualSelection,
            onCheckedChange = onCheckedChange,
        )
    }
}

@Composable
private fun SettingAutofillManualSelection(
    checked: Boolean,
    onCheckedChange: ((Boolean) -> Unit)?,
) {
    LocalSettingPaneComponents.current.KgSwitch(
        title = stringResource(Res.string.pref_item_autofill_manual_selection_title),
        text = stringResource(Res.string.pref_item_autofill_manual_selection_text),
        checked = checked,
        onCheckedChange = onCheckedChange,
    )
}
