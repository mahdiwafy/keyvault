package com.mahdiwafy.keyvault.feature.home.settings.component

import androidx.compose.runtime.Composable
import com.mahdiwafy.keyvault.common.io.launchIn
import com.mahdiwafy.keyvault.common.usecase.GetLaunchAtLogin
import com.mahdiwafy.keyvault.common.usecase.GetStartInBackground
import com.mahdiwafy.keyvault.common.usecase.PutStartInBackground
import com.mahdiwafy.keyvault.common.usecase.WindowCoroutineScope
import com.mahdiwafy.keyvault.feature.home.settings.KgSwitch
import com.mahdiwafy.keyvault.feature.home.settings.LocalSettingPaneComponents
import com.mahdiwafy.keyvault.platform.CurrentPlatform
import com.mahdiwafy.keyvault.platform.Platform
import com.mahdiwafy.keyvault.res.*
import com.mahdiwafy.keyvault.res.Res
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOf
import org.jetbrains.compose.resources.stringResource
import org.koin.core.scope.Scope

fun settingStartInBackgroundProvider(
    koinScope: Scope,
): SettingComponent {
    // Only the desktop binds the launch-at-login use cases.
    if (CurrentPlatform !is Platform.Desktop) return flowOf(null)
    return settingStartInBackgroundProvider(
        getLaunchAtLogin = koinScope.get(),
        getStartInBackground = koinScope.get(),
        putStartInBackground = koinScope.get(),
        windowCoroutineScope = koinScope.get(),
    )
}

fun settingStartInBackgroundProvider(
    getLaunchAtLogin: GetLaunchAtLogin,
    getStartInBackground: GetStartInBackground,
    putStartInBackground: PutStartInBackground,
    windowCoroutineScope: WindowCoroutineScope,
): SettingComponent = combine(
    getLaunchAtLogin(),
    getStartInBackground(),
) { launchAtLogin, startInBackground ->
    // The preference only applies to a launch at login.
    if (launchAtLogin.status?.isEnabled != true) return@combine null

    val onCheckedChange = { shouldStartInBackground: Boolean ->
        putStartInBackground(shouldStartInBackground)
            .launchIn(windowCoroutineScope)
        Unit
    }
    SettingIi(
        search = SettingIi.Search(
            group = "ux",
            tokens = listOf(
                "start",
                "background",
                "login",
            ),
        ),
    ) {
        SettingStartInBackground(
            checked = startInBackground,
            onCheckedChange = onCheckedChange,
        )
    }
}

@Composable
private fun SettingStartInBackground(
    checked: Boolean,
    onCheckedChange: ((Boolean) -> Unit)?,
) {
    LocalSettingPaneComponents.current.KgSwitch(
        title = stringResource(Res.string.pref_item_start_in_background_title),
        text = stringResource(Res.string.pref_item_start_in_background_text),
        checked = checked,
        onCheckedChange = onCheckedChange,
    )
}
