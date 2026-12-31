package com.mahdiwafy.keyvault.feature.home.settings.component

import com.mahdiwafy.keyvault.common.io.launchIn
import com.mahdiwafy.keyvault.common.service.autofill.AutofillIndexRepository
import com.mahdiwafy.keyvault.common.usecase.WindowCoroutineScope
import com.mahdiwafy.keyvault.feature.home.settings.KgSwitch
import com.mahdiwafy.keyvault.feature.home.settings.LocalSettingPaneComponents
import com.mahdiwafy.keyvault.platform.CurrentPlatform
import com.mahdiwafy.keyvault.platform.Platform
import com.mahdiwafy.keyvault.res.Res
import com.mahdiwafy.keyvault.res.pref_item_autofill_locked_suggestions_text
import com.mahdiwafy.keyvault.res.pref_item_autofill_locked_suggestions_title
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import org.jetbrains.compose.resources.stringResource
import org.koin.core.scope.Scope

fun settingAutofillLockedSuggestionsProvider(koinScope: Scope): SettingComponent {
    val platform = CurrentPlatform
    if (platform !is Platform.Mobile.Android || platform.isWatch) return flowOf(null)

    val index = koinScope.get<AutofillIndexRepository>()
    val scope = koinScope.get<WindowCoroutineScope>()
    return index.enabled.map { enabled ->
        SettingIi(
            search = SettingIi.Search(
                group = "autofill",
                tokens = listOf("autofill", "suggestions", "locked", "logins"),
            ),
        ) {
            LocalSettingPaneComponents.current.KgSwitch(
                title = stringResource(Res.string.pref_item_autofill_locked_suggestions_title),
                text = stringResource(Res.string.pref_item_autofill_locked_suggestions_text),
                checked = enabled,
                onCheckedChange = { index.setEnabled(it).launchIn(scope) },
            )
        }
    }
}
