package com.mahdiwafy.keyvault.feature.home.settings.component

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ColorLens
import androidx.compose.runtime.Composable
import com.mahdiwafy.keyvault.common.io.launchIn
import com.mahdiwafy.keyvault.common.model.AppTheme
import com.mahdiwafy.keyvault.common.usecase.GetTheme
import com.mahdiwafy.keyvault.common.usecase.GetThemeVariants
import com.mahdiwafy.keyvault.common.usecase.PutTheme
import com.mahdiwafy.keyvault.common.usecase.WindowCoroutineScope
import com.mahdiwafy.keyvault.feature.home.settings.KgPicker
import com.mahdiwafy.keyvault.feature.home.settings.LocalSettingPaneComponents
import com.mahdiwafy.keyvault.feature.localization.TextHolder
import com.mahdiwafy.keyvault.feature.localization.textResource
import com.mahdiwafy.keyvault.platform.CurrentPlatform
import com.mahdiwafy.keyvault.platform.LeContext
import com.mahdiwafy.keyvault.platform.util.hasWatch
import com.mahdiwafy.keyvault.res.*
import com.mahdiwafy.keyvault.res.Res
import com.mahdiwafy.keyvault.ui.FlatItemAction
import kotlinx.coroutines.flow.combine
import org.jetbrains.compose.resources.stringResource
import org.koin.core.scope.Scope

fun settingColorSchemeProvider(
    koinScope: Scope,
) = settingColorSchemeProvider(
    getTheme = koinScope.get(),
    getThemeVariants = koinScope.get(),
    putTheme = koinScope.get(),
    windowCoroutineScope = koinScope.get(),
    context = koinScope.get(),
)

fun settingColorSchemeProvider(
    getTheme: GetTheme,
    getThemeVariants: GetThemeVariants,
    putTheme: PutTheme,
    windowCoroutineScope: WindowCoroutineScope,
    context: LeContext,
): SettingComponent = combine(
    getTheme(),
    getThemeVariants(),
) { theme, variants ->
    if (CurrentPlatform.hasWatch()) {
        return@combine null
    }

    val text = getAppThemeTitle(theme, context)
    val dropdown = variants
        .map { themeVariant ->
            val actionSelected = theme == themeVariant
            val actionTitle = getAppThemeTitle(themeVariant, context)
            FlatItemAction(
                id = "settings.colorScheme.${themeVariant?.name ?: "system"}",
                title = TextHolder.Value(actionTitle),
                selected = actionSelected,
                onClick = {
                    putTheme(themeVariant)
                        .launchIn(windowCoroutineScope)
                },
            )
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
            ),
        ),
    ) {
        SettingColorScheme(
            text = text,
            dropdown = dropdown,
        )
    }
}

private suspend fun getAppThemeTitle(appTheme: AppTheme?, context: LeContext) = when (appTheme) {
    null -> textResource(Res.string.follow_system_settings, context)
    AppTheme.DARK -> textResource(Res.string.theme_dark, context)
    AppTheme.LIGHT -> textResource(Res.string.theme_light, context)
}

@Composable
private fun SettingColorScheme(
    text: String,
    dropdown: List<FlatItemAction>,
) {
    LocalSettingPaneComponents.current.KgPicker(
        icon = Icons.Outlined.ColorLens,
        title = stringResource(Res.string.pref_item_color_scheme_title),
        text = text,
        dropdown = dropdown,
    )
}
