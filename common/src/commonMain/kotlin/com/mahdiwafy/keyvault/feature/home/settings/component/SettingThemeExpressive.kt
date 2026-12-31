package com.mahdiwafy.keyvault.feature.home.settings.component

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Diamond
import androidx.compose.runtime.Composable
import com.mahdiwafy.keyvault.common.io.launchIn
import com.mahdiwafy.keyvault.common.usecase.GetThemeExpressive
import com.mahdiwafy.keyvault.common.usecase.PutThemeExpressive
import com.mahdiwafy.keyvault.common.usecase.WindowCoroutineScope
import com.mahdiwafy.keyvault.feature.home.settings.KgSwitch
import com.mahdiwafy.keyvault.feature.home.settings.LocalSettingPaneComponents
import com.mahdiwafy.keyvault.platform.CurrentPlatform
import com.mahdiwafy.keyvault.platform.util.hasWatch
import com.mahdiwafy.keyvault.res.*
import com.mahdiwafy.keyvault.res.Res
import kotlinx.coroutines.flow.map
import org.jetbrains.compose.resources.stringResource
import org.koin.core.scope.Scope

fun settingThemeExpressiveProvider(
    koinScope: Scope,
) = settingThemeExpressiveProvider(
    getThemeExpressive = koinScope.get(),
    putThemeExpressive = koinScope.get(),
    windowCoroutineScope = koinScope.get(),
)

fun settingThemeExpressiveProvider(
    getThemeExpressive: GetThemeExpressive,
    putThemeExpressive: PutThemeExpressive,
    windowCoroutineScope: WindowCoroutineScope,
): SettingComponent = getThemeExpressive().map { expressive ->
    // Watch has its own design not affected by the expressive
    // theme switch.
    if (CurrentPlatform.hasWatch()) {
        return@map null
    }

    val onCheckedChange = { shouldExpressive: Boolean ->
        putThemeExpressive(shouldExpressive)
            .launchIn(windowCoroutineScope)
        Unit
    }

    SettingIi(
        search = SettingIi.Search(
            group = "color_scheme",
            tokens = listOf(
                "schema",
                "color",
                "theme",
                "dark",
                "light",
                "black",
                "expressive",
                "material",
            ),
        ),
    ) {
        SettingThemeExpressive(
            checked = expressive,
            onCheckedChange = onCheckedChange,
        )
    }
}

@Composable
private fun SettingThemeExpressive(
    checked: Boolean,
    onCheckedChange: ((Boolean) -> Unit)?,
) {
    LocalSettingPaneComponents.current.KgSwitch(
        icon = Icons.Rounded.Diamond,
        title = stringResource(Res.string.pref_item_color_scheme_expressive_title),
        checked = checked,
        onCheckedChange = onCheckedChange,
    )
}
