package com.mahdiwafy.keyvault.feature.home.settings.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.FormatColorFill
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.mahdiwafy.keyvault.common.io.launchIn
import com.mahdiwafy.keyvault.common.model.AppColors
import com.mahdiwafy.keyvault.common.usecase.GetColors
import com.mahdiwafy.keyvault.common.usecase.GetColorsVariants
import com.mahdiwafy.keyvault.common.usecase.PutColors
import com.mahdiwafy.keyvault.common.usecase.WindowCoroutineScope
import com.mahdiwafy.keyvault.feature.home.settings.KgPicker
import com.mahdiwafy.keyvault.feature.home.settings.LocalSettingPaneComponents
import com.mahdiwafy.keyvault.feature.home.vault.component.FlatDropdownLayoutExpressive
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
import com.mahdiwafy.keyvault.ui.MediumEmphasisAlpha
import com.mahdiwafy.keyvault.ui.composable
import com.mahdiwafy.keyvault.ui.icons.KeyVaultTwoFa
import com.mahdiwafy.keyvault.ui.icons.icon
import com.mahdiwafy.keyvault.ui.theme.appColorScheme
import com.mahdiwafy.keyvault.ui.theme.combineAlpha
import com.mahdiwafy.keyvault.ui.theme.isDark
import kotlinx.coroutines.flow.combine
import org.jetbrains.compose.resources.stringResource
import org.koin.core.scope.Scope

fun settingColorAccentProvider(
    koinScope: Scope,
) = settingColorAccentProvider(
    getColors = koinScope.get(),
    getColorsVariants = koinScope.get(),
    putColors = koinScope.get(),
    windowCoroutineScope = koinScope.get(),
    context = koinScope.get(),
)

fun settingColorAccentProvider(
    getColors: GetColors,
    getColorsVariants: GetColorsVariants,
    putColors: PutColors,
    windowCoroutineScope: WindowCoroutineScope,
    context: LeContext,
): SettingComponent = combine(
    getColors(),
    getColorsVariants(),
) { colors, variants ->
    if (CurrentPlatform.hasWatch()) {
        return@combine null
    }

    val text = getAppColorsTitle(colors, context)
    val dropdown = variants
        .map { colorsVariant ->
            val actionSelected = colorsVariant == colors
            val actionTitle = getAppColorsTitle(colorsVariant, context)
            FlatItemAction(
                id = "settings.colorAccent.${colorsVariant?.key ?: "default"}",
                title = TextHolder.Value(actionTitle),
                selected = actionSelected,
                onClick = {
                    putColors(colorsVariant)
                        .launchIn(windowCoroutineScope)
                },
                trailing = if (colorsVariant != null) {
                    composable {
                        // For an accurate re-presentation of the color we create a
                        // proper color scheme object the same way we do it for the
                        // root keyvault theme.
                        val materialColorScheme = appColorScheme(
                            colors = colorsVariant,
                            isDarkColorScheme = MaterialTheme.colorScheme.isDark,
                        )

                        val accentColor = materialColorScheme.primary
                        Box(
                            Modifier
                                .background(accentColor, CircleShape)
                                .size(24.dp),
                        )
                    }
                } else {
                    null
                },
            )
        }

    SettingIi(
        search = SettingIi.Search(
            group = "color_scheme",
            tokens = listOf(
                "schema",
                "color",
                "accent",
                "theme",
            ),
        ),
    ) {
        SettingColorAccent(
            text = text,
            dropdown = dropdown,
        )
    }
}

private suspend fun getAppColorsTitle(appColors: AppColors?, context: LeContext) = when (appColors) {
    null -> textResource(Res.string.follow_system_settings, context)
    else -> appColors.title
}

@Composable
private fun SettingColorAccent(
    text: String,
    dropdown: List<FlatItemAction>,
) {
    LocalSettingPaneComponents.current.KgPicker(
        icon = Icons.Outlined.FormatColorFill,
        title = stringResource(Res.string.pref_item_color_accent_title),
        text = text,
        trailing = {
            Box(
                Modifier
                    .background(MaterialTheme.colorScheme.primary, CircleShape)
                    .size(24.dp),
            )
        },
        dropdown = dropdown,
    )
}
