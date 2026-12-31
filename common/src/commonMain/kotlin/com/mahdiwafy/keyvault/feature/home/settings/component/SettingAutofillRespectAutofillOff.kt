package com.mahdiwafy.keyvault.feature.home.settings.component

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.mahdiwafy.keyvault.common.io.launchIn
import com.mahdiwafy.keyvault.common.usecase.GetAutofillRespectAutofillOff
import com.mahdiwafy.keyvault.common.usecase.PutAutofillRespectAutofillOff
import com.mahdiwafy.keyvault.common.usecase.WindowCoroutineScope
import com.mahdiwafy.keyvault.feature.home.settings.LocalSettingPaneComponents
import com.mahdiwafy.keyvault.res.*
import com.mahdiwafy.keyvault.res.Res
import com.mahdiwafy.keyvault.ui.MediumEmphasisAlpha
import com.mahdiwafy.keyvault.ui.theme.combineAlpha
import kotlinx.coroutines.flow.map
import org.jetbrains.compose.resources.stringResource
import org.koin.core.scope.Scope

fun settingAutofillRespectAutofillOffProvider(
    koinScope: Scope,
) = settingAutofillRespectAutofillOffProvider(
    getAutofillRespectAutofillOff = koinScope.get(),
    putAutofillRespectAutofillOff = koinScope.get(),
    windowCoroutineScope = koinScope.get(),
)

fun settingAutofillRespectAutofillOffProvider(
    getAutofillRespectAutofillOff: GetAutofillRespectAutofillOff,
    putAutofillRespectAutofillOff: PutAutofillRespectAutofillOff,
    windowCoroutineScope: WindowCoroutineScope,
): SettingComponent = getAutofillRespectAutofillOff().map { respectAutofillOff ->
    val onCheckedChange = { shouldRespectAutofillOff: Boolean ->
        putAutofillRespectAutofillOff(shouldRespectAutofillOff)
            .launchIn(windowCoroutineScope)
        Unit
    }

    SettingIi(
        search = SettingIi.Search(
            group = "autofill",
            tokens = listOf(
                "autofill",
                "flag",
            ),
        ),
    ) {
        SettingAutofillRespectAutofillOff(
            checked = respectAutofillOff,
            onCheckedChange = onCheckedChange,
        )
    }
}

@Composable
private fun SettingAutofillRespectAutofillOff(
    checked: Boolean,
    onCheckedChange: ((Boolean) -> Unit)?,
) {
    LocalSettingPaneComponents.current.KgSwitch(
        icon = null,
        title = {
            Text(
                text = stringResource(Res.string.pref_item_autofill_respect_autofill_disabled_title),
            )
        },
        text = {
            Column {
                Text(
                    text = stringResource(Res.string.pref_item_autofill_respect_autofill_disabled_text),
                )
                Spacer(
                    modifier = Modifier
                        .height(8.dp),
                )
                Text(
                    color = LocalContentColor.current
                        .combineAlpha(MediumEmphasisAlpha),
                    style = MaterialTheme.typography.bodySmall,
                    text = stringResource(Res.string.pref_item_autofill_respect_autofill_disabled_note),
                )
            }
        },
        checked = checked,
        onCheckedChange = onCheckedChange,
    )
}
