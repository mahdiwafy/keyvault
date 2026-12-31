package com.mahdiwafy.keyvault.feature.home.settings.component

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Extension
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import com.mahdiwafy.keyvault.common.service.browser.BrowserExtensionService
import com.mahdiwafy.keyvault.feature.home.settings.LocalSettingPaneComponents
import com.mahdiwafy.keyvault.feature.home.settings.browser.BrowserExtensionSettingsRoute
import com.mahdiwafy.keyvault.feature.navigation.LocalNavigationController
import com.mahdiwafy.keyvault.feature.navigation.NavigationIntent
import com.mahdiwafy.keyvault.res.Res
import com.mahdiwafy.keyvault.res.browser_extension_pairings_count_plural
import com.mahdiwafy.keyvault.res.browser_extension_title
import com.mahdiwafy.keyvault.ui.icons.ChevronIcon
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import org.koin.core.scope.Scope

fun settingBrowserExtensionSettingsProvider(
    koinScope: Scope,
) = browserExtensionSettingProvider {
    settingBrowserExtensionSettingsProvider(
        browserExtensionService = koinScope.get(),
    )
}

fun settingBrowserExtensionSettingsProvider(
    browserExtensionService: BrowserExtensionService,
): SettingComponent = browserExtensionService.state
    // Builds without the CLI agent, which relays the extensions, do not offer it.
    .map { state -> state.pairings.size.takeIf { state.supported } }
    .distinctUntilChanged()
    .map { pairings ->
        if (pairings == null) {
            return@map null
        }

        SettingIi(
            platformClasses = browserExtensionPlatformClasses,
            search = SettingIi.Search(
                group = "autofill",
                tokens = browserExtensionSearchTokens,
            ),
        ) {
            val navigation by rememberUpdatedState(LocalNavigationController.current)
            LocalSettingPaneComponents.current.KgAction(
                icon = Icons.Outlined.Extension,
                title = {
                    Text(stringResource(Res.string.browser_extension_title))
                },
                text = {
                    Text(
                        pluralStringResource(
                            Res.plurals.browser_extension_pairings_count_plural,
                            pairings,
                            pairings,
                        ),
                    )
                },
                trailing = { ChevronIcon() },
                onClick = {
                    navigation.queue(NavigationIntent.NavigateToRoute(BrowserExtensionSettingsRoute))
                },
            )
        }
    }
