package com.mahdiwafy.keyvault.feature.home.settings.component

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Label
import androidx.compose.material3.LocalMinimumInteractiveComponentSize
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.unit.Dp
import arrow.core.partially1
import com.mahdiwafy.keyvault.common.io.launchIn
import com.mahdiwafy.keyvault.common.usecase.GetAutofillCopyTotp
import com.mahdiwafy.keyvault.common.usecase.PutAutofillCopyTotp
import com.mahdiwafy.keyvault.common.usecase.WindowCoroutineScope
import com.mahdiwafy.keyvault.feature.home.settings.KgSwitch
import com.mahdiwafy.keyvault.feature.home.settings.LocalSettingPaneComponents
import com.mahdiwafy.keyvault.feature.home.vault.component.FlatItemLayoutExpressive
import com.mahdiwafy.keyvault.res.*
import com.mahdiwafy.keyvault.res.Res
import com.mahdiwafy.keyvault.ui.FlatItem
import com.mahdiwafy.keyvault.ui.FlatItemTextContent
import kotlinx.coroutines.flow.map
import org.jetbrains.compose.resources.stringResource
import org.koin.core.scope.Scope

fun settingAutofillCopyTotpProvider(
    koinScope: Scope,
) = settingAutofillCopyTotpProvider(
    getAutofillCopyTotp = koinScope.get(),
    putAutofillCopyTotp = koinScope.get(),
    windowCoroutineScope = koinScope.get(),
)

fun settingAutofillCopyTotpProvider(
    getAutofillCopyTotp: GetAutofillCopyTotp,
    putAutofillCopyTotp: PutAutofillCopyTotp,
    windowCoroutineScope: WindowCoroutineScope,
): SettingComponent = getAutofillCopyTotp().map { copyTotp ->
    val onCheckedChange = { shouldCopyTotp: Boolean ->
        putAutofillCopyTotp(shouldCopyTotp)
            .launchIn(windowCoroutineScope)
        Unit
    }

    SettingIi(
        search = SettingIi.Search(
            group = "autofill",
            tokens = listOf(
                "autofill",
                "copy",
                "totp",
                "password",
                "one-time",
            ),
        ),
    ) {
        SettingAutofillCopyTotp(
            checked = copyTotp,
            onCheckedChange = onCheckedChange,
        )
    }
}

@Composable
private fun SettingAutofillCopyTotp(
    checked: Boolean,
    onCheckedChange: ((Boolean) -> Unit)?,
) {
    LocalSettingPaneComponents.current.KgSwitch(
        icon = null,
        title = stringResource(Res.string.pref_item_autofill_auto_copy_otp_title),
        text = stringResource(Res.string.pref_item_autofill_auto_copy_otp_text),
        checked = checked,
        onCheckedChange = onCheckedChange,
    )
}
