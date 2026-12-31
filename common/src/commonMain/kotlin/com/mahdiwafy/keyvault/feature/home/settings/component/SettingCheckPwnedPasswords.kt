package com.mahdiwafy.keyvault.feature.home.settings.component

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.mahdiwafy.keyvault.common.io.launchIn
import com.mahdiwafy.keyvault.common.usecase.GetCheckPwnedPasswords
import com.mahdiwafy.keyvault.common.usecase.PutCheckPwnedPasswords
import com.mahdiwafy.keyvault.common.usecase.WindowCoroutineScope
import com.mahdiwafy.keyvault.feature.home.settings.KgSwitch
import com.mahdiwafy.keyvault.feature.home.settings.LocalSettingPaneComponents
import com.mahdiwafy.keyvault.res.*
import com.mahdiwafy.keyvault.res.Res
import com.mahdiwafy.keyvault.ui.icons.KeyVaultPwnedPassword
import com.mahdiwafy.keyvault.ui.poweredby.PoweredByHaveibeenpwned
import com.mahdiwafy.keyvault.ui.theme.Dimens
import kotlinx.coroutines.flow.map
import org.jetbrains.compose.resources.stringResource
import org.koin.core.scope.Scope

fun settingCheckPwnedPasswordsProvider(
    koinScope: Scope,
) = settingCheckPwnedPasswordsProvider(
    getCheckPwnedPasswords = koinScope.get(),
    putCheckPwnedPasswords = koinScope.get(),
    windowCoroutineScope = koinScope.get(),
)

fun settingCheckPwnedPasswordsProvider(
    getCheckPwnedPasswords: GetCheckPwnedPasswords,
    putCheckPwnedPasswords: PutCheckPwnedPasswords,
    windowCoroutineScope: WindowCoroutineScope,
): SettingComponent = getCheckPwnedPasswords().map { checkPwnedPasswords ->
    val onCheckedChange = { shouldCheckPwnedPasswords: Boolean ->
        putCheckPwnedPasswords(shouldCheckPwnedPasswords)
            .launchIn(windowCoroutineScope)
        Unit
    }

    SettingIi {
        SettingCheckPwnedPasswords(
            checked = checkPwnedPasswords,
            onCheckedChange = onCheckedChange,
        )
    }
}

@Composable
private fun SettingCheckPwnedPasswords(
    checked: Boolean,
    onCheckedChange: ((Boolean) -> Unit)?,
) {
    LocalSettingPaneComponents.current.KgSwitch(
        icon = Icons.Outlined.KeyVaultPwnedPassword,
        title = stringResource(Res.string.pref_item_check_pwned_passwords_title),
        text = stringResource(Res.string.watchtower_item_pwned_passwords_text),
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
