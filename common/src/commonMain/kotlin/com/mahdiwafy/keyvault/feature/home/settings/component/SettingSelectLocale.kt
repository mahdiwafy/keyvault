package com.mahdiwafy.keyvault.feature.home.settings.component

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.Screenshot
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.mahdiwafy.keyvault.common.io.launchIn
import com.mahdiwafy.keyvault.common.usecase.GetLocale
import com.mahdiwafy.keyvault.common.usecase.GetLocaleVariants
import com.mahdiwafy.keyvault.common.usecase.PutLocale
import com.mahdiwafy.keyvault.common.usecase.WindowCoroutineScope
import com.mahdiwafy.keyvault.feature.home.settings.KgPicker
import com.mahdiwafy.keyvault.feature.home.settings.LocalSettingPaneComponents
import com.mahdiwafy.keyvault.feature.home.vault.component.FlatDropdownSimpleExpressive
import com.mahdiwafy.keyvault.feature.localization.TextHolder
import com.mahdiwafy.keyvault.feature.localization.textResource
import com.mahdiwafy.keyvault.feature.navigation.LocalNavigationController
import com.mahdiwafy.keyvault.feature.navigation.NavigationIntent
import com.mahdiwafy.keyvault.platform.CurrentPlatform
import com.mahdiwafy.keyvault.platform.LeContext
import com.mahdiwafy.keyvault.platform.LeLocale
import com.mahdiwafy.keyvault.platform.util.hasBrowser
import com.mahdiwafy.keyvault.res.*
import com.mahdiwafy.keyvault.res.Res
import com.mahdiwafy.keyvault.ui.FlatDropdown
import com.mahdiwafy.keyvault.ui.FlatItemAction
import com.mahdiwafy.keyvault.ui.FlatItemTextContent
import com.mahdiwafy.keyvault.ui.MediumEmphasisAlpha
import com.mahdiwafy.keyvault.ui.icons.icon
import com.mahdiwafy.keyvault.ui.theme.combineAlpha
import kotlinx.coroutines.flow.combine
import org.jetbrains.compose.resources.stringResource
import org.koin.core.scope.Scope

fun settingSelectLocaleProvider(
    koinScope: Scope,
) = settingSelectLocaleProvider(
    getLocale = koinScope.get(),
    getLocaleVariants = koinScope.get(),
    putLocale = koinScope.get(),
    windowCoroutineScope = koinScope.get(),
    context = koinScope.get(),
)

fun settingSelectLocaleProvider(
    getLocale: GetLocale,
    getLocaleVariants: GetLocaleVariants,
    putLocale: PutLocale,
    windowCoroutineScope: WindowCoroutineScope,
    context: LeContext,
): SettingComponent = combine(
    getLocale(),
    getLocaleVariants(),
) { locale, variants ->
    val text = getLocaleTitle(locale, context)
    val dropdown = variants
        .map { localeVariant ->
            val title = getLocaleTitle(localeVariant, context)
            LocaleItem(
                locale = localeVariant,
                title = title,
            )
        }
        .sortedWith(
            compareBy(
                { it.locale != null },
                { it.title },
            ),
        )
        .map { item ->
            val actionSelected = locale == item.locale
            FlatItemAction(
                id = "settings.locale.${item.locale ?: "system"}",
                // leading = if (item.locale != null) null else icon(Icons.Outlined.AutoAwesome),
                title = TextHolder.Value(item.title),
                selected = actionSelected,
                onClick = {
                    putLocale(item.locale)
                        .launchIn(windowCoroutineScope)
                },
            )
        }

    SettingIi(
        search = SettingIi.Search(
            group = "locale",
            tokens = listOf(
                "locale",
                "language",
                "translate",
            ),
        ),
    ) {
        val navigationController by rememberUpdatedState(LocalNavigationController.current)
        val hasBrowser = CurrentPlatform
            .hasBrowser()
        SettingLocale(
            text = text,
            dropdown = dropdown,
            onHelpTranslate = if (hasBrowser) {
                // lambda
                {
                    val intent = NavigationIntent.NavigateToBrowser(
                        url = "https://crowdin.com/project/keyvault",
                    )
                    navigationController.queue(intent)
                }
            } else {
                null
            },
        )
    }
}

private data class LocaleItem(
    val locale: String?,
    val title: String,
)

private suspend fun getLocaleTitle(locale: String?, context: LeContext) = locale
    ?.let {
        LeLocale.displayName(it)
    }
    ?: textResource(Res.string.follow_system_settings, context)

@Composable
private fun SettingLocale(
    text: String,
    dropdown: List<FlatItemAction>,
    onHelpTranslate: (() -> Unit)? = null,
) {
    LocalSettingPaneComponents.current.KgPicker(
        icon = Icons.Outlined.Language,
        title = stringResource(Res.string.pref_item_locale_title),
        text = text,
        footer = if (onHelpTranslate != null) {
            // composable
            {
                TextButton(
                    modifier = Modifier
                        .padding(
                            horizontal = getSettingsButtonStartPadding(),
                            vertical = 4.dp,
                        ),
                    onClick = {
                        onHelpTranslate()
                    },
                ) {
                    Text(
                        text = stringResource(Res.string.pref_item_locale_help_translation_button),
                    )
                }
            }
        } else {
            null
        },
        dropdown = dropdown,
    )
}
