package com.mahdiwafy.keyvault.feature.home.settings.component

import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.mahdiwafy.keyvault.common.io.launchIn
import com.mahdiwafy.keyvault.common.usecase.GetCheckPwnedServices
import com.mahdiwafy.keyvault.common.usecase.PutCheckPwnedServices
import com.mahdiwafy.keyvault.common.usecase.WindowCoroutineScope
import com.mahdiwafy.keyvault.feature.home.settings.KgSwitch
import com.mahdiwafy.keyvault.feature.home.settings.LocalSettingPaneComponents
import com.mahdiwafy.keyvault.res.*
import com.mahdiwafy.keyvault.res.Res
import com.mahdiwafy.keyvault.ui.poweredby.PoweredByHaveibeenpwned
import com.mahdiwafy.keyvault.ui.theme.Dimens
import kotlinx.coroutines.flow.map
import org.jetbrains.compose.resources.stringResource
import org.koin.core.scope.Scope

fun settingCheckPwnedServicesProvider(
    koinScope: Scope,
) = settingCheckPwnedServicesProvider(
    getCheckPwnedServices = koinScope.get(),
    putCheckPwnedServices = koinScope.get(),
    windowCoroutineScope = koinScope.get(),
)

fun settingCheckPwnedServicesProvider(
    getCheckPwnedServices: GetCheckPwnedServices,
    putCheckPwnedServices: PutCheckPwnedServices,
    windowCoroutineScope: WindowCoroutineScope,
): SettingComponent = getCheckPwnedServices().map { checkPwnedServices ->
    val onCheckedChange = { shouldCheckPwnedServices: Boolean ->
        putCheckPwnedServices(shouldCheckPwnedServices)
            .launchIn(windowCoroutineScope)
        Unit
    }

    SettingIi {
        SettingCheckPwnedServices(
            checked = checkPwnedServices,
            onCheckedChange = onCheckedChange,
        )
    }
}

@Composable
private fun SettingCheckPwnedServices(
    checked: Boolean,
    onCheckedChange: ((Boolean) -> Unit)?,
) {
    LocalSettingPaneComponents.current.KgSwitch(
        title = stringResource(Res.string.pref_item_check_pwned_services_title),
        text = stringResource(Res.string.watchtower_item_vulnerable_accounts_text),
        footer = {
            PoweredByHaveibeenpwned(
                modifier = Modifier
                    .padding(
                        horizontal = Dimens.contentPadding,
                        vertical = 4.dp,
                    ),
            )
        },
        checked = checked,
        onCheckedChange = onCheckedChange,
    )
}
