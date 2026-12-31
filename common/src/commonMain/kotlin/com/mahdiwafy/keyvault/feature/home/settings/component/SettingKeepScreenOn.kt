package com.mahdiwafy.keyvault.feature.home.settings.component

import androidx.compose.runtime.Composable
import com.mahdiwafy.keyvault.common.io.launchIn
import com.mahdiwafy.keyvault.common.usecase.GetKeepScreenOn
import com.mahdiwafy.keyvault.common.usecase.PutKeepScreenOn
import com.mahdiwafy.keyvault.common.usecase.WindowCoroutineScope
import com.mahdiwafy.keyvault.feature.home.settings.KgSwitch
import com.mahdiwafy.keyvault.feature.home.settings.LocalSettingPaneComponents
import com.mahdiwafy.keyvault.res.*
import com.mahdiwafy.keyvault.res.Res
import kotlinx.coroutines.flow.map
import org.jetbrains.compose.resources.stringResource
import org.koin.core.scope.Scope

fun settingKeepScreenOnProvider(
    koinScope: Scope,
) = settingKeepScreenOnProvider(
    getKeepScreenOn = koinScope.get(),
    putKeepScreenOn = koinScope.get(),
    windowCoroutineScope = koinScope.get(),
)

fun settingKeepScreenOnProvider(
    getKeepScreenOn: GetKeepScreenOn,
    putKeepScreenOn: PutKeepScreenOn,
    windowCoroutineScope: WindowCoroutineScope,
): SettingComponent = getKeepScreenOn().map { keepScreenOn ->
    val onCheckedChange = { shouldKeepScreenOn: Boolean ->
        putKeepScreenOn(shouldKeepScreenOn)
            .launchIn(windowCoroutineScope)
        Unit
    }

    SettingIi(
        search = SettingIi.Search(
            group = "ui",
            tokens = listOf(
                "screen",
                "on",
                "keep",
            ),
        ),
    ) {
        SettingKeepScreenOn(
            checked = keepScreenOn,
            onCheckedChange = onCheckedChange,
        )
    }
}

@Composable
private fun SettingKeepScreenOn(
    checked: Boolean,
    onCheckedChange: ((Boolean) -> Unit)?,
) {
    LocalSettingPaneComponents.current.KgSwitch(
        title = stringResource(Res.string.pref_item_keep_screen_on_title),
        checked = checked,
        onCheckedChange = onCheckedChange,
    )
}
