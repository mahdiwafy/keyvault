package com.mahdiwafy.keyvault.feature.home.settings.component

import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.mahdiwafy.keyvault.common.io.launchIn
import com.mahdiwafy.keyvault.common.usecase.GetCheckPasskeys
import com.mahdiwafy.keyvault.common.usecase.PutCheckPasskeys
import com.mahdiwafy.keyvault.common.usecase.WindowCoroutineScope
import com.mahdiwafy.keyvault.feature.home.settings.KgSwitch
import com.mahdiwafy.keyvault.feature.home.settings.LocalSettingPaneComponents
import com.mahdiwafy.keyvault.res.*
import com.mahdiwafy.keyvault.res.Res
import com.mahdiwafy.keyvault.ui.poweredby.PoweredByPasskeys
import com.mahdiwafy.keyvault.ui.theme.Dimens
import kotlinx.coroutines.flow.map
import org.jetbrains.compose.resources.stringResource
import org.koin.core.scope.Scope

fun settingCheckPasskeysProvider(
    koinScope: Scope,
) = settingCheckPasskeysProvider(
    getCheckPasskeys = koinScope.get(),
    putCheckPasskeys = koinScope.get(),
    windowCoroutineScope = koinScope.get(),
)

fun settingCheckPasskeysProvider(
    getCheckPasskeys: GetCheckPasskeys,
    putCheckPasskeys: PutCheckPasskeys,
    windowCoroutineScope: WindowCoroutineScope,
): SettingComponent = getCheckPasskeys().map { checkPasskeys ->
    val onCheckedChange = { shouldCheckPasskeys: Boolean ->
        putCheckPasskeys(shouldCheckPasskeys)
            .launchIn(windowCoroutineScope)
        Unit
    }

    SettingIi {
        SettingCheckPasskeys(
            checked = checkPasskeys,
            onCheckedChange = onCheckedChange,
        )
    }
}

@Composable
private fun SettingCheckPasskeys(
    checked: Boolean,
    onCheckedChange: ((Boolean) -> Unit)?,
) {
    LocalSettingPaneComponents.current.KgSwitch(
        title = stringResource(Res.string.pref_item_check_inactive_passkeys_title),
        text = stringResource(Res.string.watchtower_item_inactive_passkey_text),
        footer = {
            PoweredByPasskeys(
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
