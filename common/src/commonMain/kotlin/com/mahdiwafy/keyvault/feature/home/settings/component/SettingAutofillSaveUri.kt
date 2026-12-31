package com.mahdiwafy.keyvault.feature.home.settings.component

import androidx.compose.runtime.Composable
import com.mahdiwafy.keyvault.common.io.launchIn
import com.mahdiwafy.keyvault.common.usecase.GetAutofillSaveUri
import com.mahdiwafy.keyvault.common.usecase.GetCanWrite
import com.mahdiwafy.keyvault.common.usecase.PutAutofillSaveUri
import com.mahdiwafy.keyvault.common.usecase.WindowCoroutineScope
import com.mahdiwafy.keyvault.feature.home.settings.KgSwitch
import com.mahdiwafy.keyvault.feature.home.settings.LocalSettingPaneComponents
import com.mahdiwafy.keyvault.res.*
import com.mahdiwafy.keyvault.res.Res
import kotlinx.coroutines.flow.combine
import org.jetbrains.compose.resources.stringResource
import org.koin.core.scope.Scope

fun settingAutofillSaveUriProvider(
    koinScope: Scope,
) = settingAutofillSaveUriProvider(
    getCanWrite = koinScope.get(),
    getAutofillSaveUri = koinScope.get(),
    putAutofillSaveUri = koinScope.get(),
    windowCoroutineScope = koinScope.get(),
)

fun settingAutofillSaveUriProvider(
    getCanWrite: GetCanWrite,
    getAutofillSaveUri: GetAutofillSaveUri,
    putAutofillSaveUri: PutAutofillSaveUri,
    windowCoroutineScope: WindowCoroutineScope,
): SettingComponent = run {
    val onCheckedChange = { shouldSaveRequest: Boolean ->
        putAutofillSaveUri(shouldSaveRequest)
            .launchIn(windowCoroutineScope)
        Unit
    }

    combine(
        getCanWrite(),
        getAutofillSaveUri(),
    ) { canWrite, saveUri ->
        SettingIi(
            search = SettingIi.Search(
                group = "autofill",
                tokens = listOf(
                    "autofill",
                    "save",
                ),
            ),
        ) {
            SettingAutofillSaveUri(
                checked = saveUri,
                onCheckedChange = onCheckedChange.takeIf { canWrite },
            )
        }
    }
}

@Composable
private fun SettingAutofillSaveUri(
    checked: Boolean,
    onCheckedChange: ((Boolean) -> Unit)?,
) {
    LocalSettingPaneComponents.current.KgSwitch(
        title = stringResource(Res.string.pref_item_autofill_auto_save_source_title),
        checked = checked,
        onCheckedChange = onCheckedChange,
    )
}
