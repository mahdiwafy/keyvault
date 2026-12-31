package com.mahdiwafy.keyvault.feature.home.settings.component

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.runtime.Composable
import com.mahdiwafy.keyvault.common.io.launchIn
import com.mahdiwafy.keyvault.common.usecase.GetConcealFields
import com.mahdiwafy.keyvault.common.usecase.PutConcealFields
import com.mahdiwafy.keyvault.common.usecase.WindowCoroutineScope
import com.mahdiwafy.keyvault.feature.home.settings.KgSwitch
import com.mahdiwafy.keyvault.feature.home.settings.LocalSettingPaneComponents
import com.mahdiwafy.keyvault.res.*
import com.mahdiwafy.keyvault.res.Res
import kotlinx.coroutines.flow.map
import org.jetbrains.compose.resources.stringResource
import org.koin.core.scope.Scope

fun settingConcealFieldsProvider(
    koinScope: Scope,
) = settingConcealFieldsProvider(
    getConcealFields = koinScope.get(),
    putConcealFields = koinScope.get(),
    windowCoroutineScope = koinScope.get(),
)

fun settingConcealFieldsProvider(
    getConcealFields: GetConcealFields,
    putConcealFields: PutConcealFields,
    windowCoroutineScope: WindowCoroutineScope,
): SettingComponent = getConcealFields().map { concealFields ->
    val onCheckedChange = { shouldConcealFields: Boolean ->
        putConcealFields(shouldConcealFields)
            .launchIn(windowCoroutineScope)
        Unit
    }

    SettingIi(
        search = SettingIi.Search(
            group = "conceal",
            tokens = listOf(
                "conceal",
            ),
        ),
    ) {
        SettingConcealedFields(
            checked = concealFields,
            onCheckedChange = onCheckedChange,
        )
    }
}

@Composable
private fun SettingConcealedFields(
    checked: Boolean,
    onCheckedChange: ((Boolean) -> Unit)?,
) {
    val icon = if (checked) {
        Icons.Outlined.VisibilityOff
    } else Icons.Outlined.Visibility
    LocalSettingPaneComponents.current.KgSwitch(
        icon = icon,
        title = stringResource(Res.string.pref_item_conceal_fields_title),
        text = stringResource(Res.string.pref_item_conceal_fields_text),
        checked = checked,
        onCheckedChange = onCheckedChange,
    )
}
