package com.mahdiwafy.keyvault.feature.home.settings.component

import androidx.compose.material.icons.Icons
import androidx.compose.runtime.Composable
import com.mahdiwafy.keyvault.common.io.launchIn
import com.mahdiwafy.keyvault.common.usecase.GetThemeUseAmoledDark
import com.mahdiwafy.keyvault.common.usecase.PutThemeUseAmoledDark
import com.mahdiwafy.keyvault.common.usecase.WindowCoroutineScope
import com.mahdiwafy.keyvault.feature.home.settings.KgSwitch
import com.mahdiwafy.keyvault.feature.home.settings.LocalSettingPaneComponents
import com.mahdiwafy.keyvault.platform.CurrentPlatform
import com.mahdiwafy.keyvault.platform.util.hasWatch
import com.mahdiwafy.keyvault.res.*
import com.mahdiwafy.keyvault.res.Res
import com.mahdiwafy.keyvault.ui.icons.Stub
import kotlinx.coroutines.flow.map
import org.jetbrains.compose.resources.stringResource
import org.koin.core.scope.Scope

fun settingThemeUseAmoledDarkProvider(
    koinScope: Scope,
) = settingThemeUseAmoledDarkProvider(
    getThemeUseAmoledDark = koinScope.get(),
    putThemeUseAmoledDark = koinScope.get(),
    windowCoroutineScope = koinScope.get(),
)

fun settingThemeUseAmoledDarkProvider(
    getThemeUseAmoledDark: GetThemeUseAmoledDark,
    putThemeUseAmoledDark: PutThemeUseAmoledDark,
    windowCoroutineScope: WindowCoroutineScope,
): SettingComponent = getThemeUseAmoledDark().map { useAmoledDark ->
    if (CurrentPlatform.hasWatch()) {
        return@map null
    }

    val onCheckedChange = { shouldUseAmoledDark: Boolean ->
        putThemeUseAmoledDark(shouldUseAmoledDark)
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
            ),
        ),
    ) {
        SettingThemeUseAmoledDark(
            checked = useAmoledDark,
            onCheckedChange = onCheckedChange,
        )
    }
}

@Composable
private fun SettingThemeUseAmoledDark(
    checked: Boolean,
    onCheckedChange: ((Boolean) -> Unit)?,
) {
    LocalSettingPaneComponents.current.KgSwitch(
        icon = Icons.Stub,
        title = stringResource(Res.string.pref_item_color_scheme_amoled_dark_title),
        checked = checked,
        onCheckedChange = onCheckedChange,
    )
}
