package com.mahdiwafy.keyvault.feature.home.settings.component

import androidx.compose.foundation.layout.RowScope
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ColorLens
import androidx.compose.material.icons.outlined.FontDownload
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import com.mahdiwafy.keyvault.common.io.launchIn
import com.mahdiwafy.keyvault.common.model.AppFont
import com.mahdiwafy.keyvault.common.usecase.GetFont
import com.mahdiwafy.keyvault.common.usecase.GetFontVariants
import com.mahdiwafy.keyvault.common.usecase.PutFont
import com.mahdiwafy.keyvault.common.usecase.WindowCoroutineScope
import com.mahdiwafy.keyvault.feature.home.settings.KgPicker
import com.mahdiwafy.keyvault.feature.home.settings.LocalSettingPaneComponents
import com.mahdiwafy.keyvault.feature.home.vault.component.FlatDropdownSimpleExpressive
import com.mahdiwafy.keyvault.feature.localization.TextHolder
import com.mahdiwafy.keyvault.feature.localization.textResource
import com.mahdiwafy.keyvault.platform.CurrentPlatform
import com.mahdiwafy.keyvault.platform.LeContext
import com.mahdiwafy.keyvault.platform.util.hasWatch
import com.mahdiwafy.keyvault.res.*
import com.mahdiwafy.keyvault.res.Res
import com.mahdiwafy.keyvault.ui.FlatDropdown
import com.mahdiwafy.keyvault.ui.FlatItemAction
import com.mahdiwafy.keyvault.ui.FlatItemTextContent
import com.mahdiwafy.keyvault.ui.icons.icon
import kotlinx.coroutines.flow.combine
import org.jetbrains.compose.resources.stringResource
import org.koin.core.scope.Scope

fun settingFontProvider(
    koinScope: Scope,
) = settingFontProvider(
    getFont = koinScope.get(),
    getFontVariants = koinScope.get(),
    putFont = koinScope.get(),
    windowCoroutineScope = koinScope.get(),
    context = koinScope.get(),
)

fun settingFontProvider(
    getFont: GetFont,
    getFontVariants: GetFontVariants,
    putFont: PutFont,
    windowCoroutineScope: WindowCoroutineScope,
    context: LeContext,
): SettingComponent = combine(
    getFont(),
    getFontVariants(),
) { font, variants ->
    if (CurrentPlatform.hasWatch()) {
        return@combine null
    }

    val text = getAppFontTitle(font, context)
    val dropdown = variants
        .map { fontVariant ->
            val actionSelected = fontVariant == font
            val actionTitle = getAppFontTitle(fontVariant, context)
            val actionText = getAppFontText(fontVariant, context)
            FlatItemAction(
                id = "settings.font.${fontVariant?.name ?: "default"}",
                title = TextHolder.Value(actionTitle),
                text = actionText?.let(TextHolder::Value),
                selected = actionSelected,
                onClick = {
                    putFont(fontVariant)
                        .launchIn(windowCoroutineScope)
                },
            )
        }

    SettingIi(
        search = SettingIi.Search(
            group = "font",
            tokens = listOf(
                "font",
                "family",
            ),
        ),
    ) {
        SettingFont(
            text = text,
            dropdown = dropdown,
        )
    }
}

private suspend fun getAppFontTitle(appFont: AppFont?, context: LeContext) = when (appFont) {
    null -> textResource(Res.string.follow_system_settings, context)
    AppFont.ROBOTO -> "Roboto"
    AppFont.NOTO -> "Noto"
    AppFont.ATKINSON_HYPERLEGIBLE -> "Atkinson Hyperlegible"
}

private suspend fun getAppFontText(appFont: AppFont?, context: LeContext) = when (appFont) {
    null -> null
    AppFont.ROBOTO -> null
    AppFont.NOTO -> null
    AppFont.ATKINSON_HYPERLEGIBLE -> textResource(
        Res.string.font_atkinson_hyperlegible_text,
        context,
    )
}

@Composable
private fun SettingFont(
    text: String,
    dropdown: List<FlatItemAction>,
) {
    LocalSettingPaneComponents.current.KgPicker(
        icon = Icons.Outlined.FontDownload,
        title = stringResource(Res.string.pref_item_font_title),
        text = text,
        dropdown = dropdown,
    )
}
