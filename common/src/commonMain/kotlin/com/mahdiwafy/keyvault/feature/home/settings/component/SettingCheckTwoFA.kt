package com.mahdiwafy.keyvault.feature.home.settings.component

import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.mahdiwafy.keyvault.common.io.launchIn
import com.mahdiwafy.keyvault.common.usecase.GetCheckTwoFA
import com.mahdiwafy.keyvault.common.usecase.PutCheckTwoFA
import com.mahdiwafy.keyvault.common.usecase.WindowCoroutineScope
import com.mahdiwafy.keyvault.feature.home.settings.KgSwitch
import com.mahdiwafy.keyvault.feature.home.settings.LocalSettingPaneComponents
import com.mahdiwafy.keyvault.res.*
import com.mahdiwafy.keyvault.res.Res
import com.mahdiwafy.keyvault.ui.poweredby.PoweredBy2factorauth
import com.mahdiwafy.keyvault.ui.theme.Dimens
import kotlinx.coroutines.flow.map
import org.jetbrains.compose.resources.stringResource
import org.koin.core.scope.Scope

fun settingCheckTwoFAProvider(
    koinScope: Scope,
) = settingCheckTwoFAProvider(
    getCheckTwoFA = koinScope.get(),
    putCheckTwoFA = koinScope.get(),
    windowCoroutineScope = koinScope.get(),
)

fun settingCheckTwoFAProvider(
    getCheckTwoFA: GetCheckTwoFA,
    putCheckTwoFA: PutCheckTwoFA,
    windowCoroutineScope: WindowCoroutineScope,
): SettingComponent = getCheckTwoFA().map { checkTwoFA ->
    val onCheckedChange = { shouldCheckTwoFA: Boolean ->
        putCheckTwoFA(shouldCheckTwoFA)
            .launchIn(windowCoroutineScope)
        Unit
    }

    SettingIi {
        SettingCheckTwoFA(
            checked = checkTwoFA,
            onCheckedChange = onCheckedChange,
        )
    }
}

@Composable
private fun SettingCheckTwoFA(
    checked: Boolean,
    onCheckedChange: ((Boolean) -> Unit)?,
) {
    LocalSettingPaneComponents.current.KgSwitch(
        title = stringResource(Res.string.pref_item_check_inactive_2fa_title),
        text = stringResource(Res.string.watchtower_item_inactive_2fa_text),
        footer = {
            PoweredBy2factorauth(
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
