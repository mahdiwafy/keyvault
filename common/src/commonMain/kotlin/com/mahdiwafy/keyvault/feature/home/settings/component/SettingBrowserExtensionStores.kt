package com.mahdiwafy.keyvault.feature.home.settings.component

import androidx.compose.material.icons.Icons
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.graphics.vector.ImageVector
import com.mahdiwafy.keyvault.URL_BROWSER_EXTENSION_CHROME
import com.mahdiwafy.keyvault.URL_BROWSER_EXTENSION_EDGE
import com.mahdiwafy.keyvault.URL_BROWSER_EXTENSION_FIREFOX
import com.mahdiwafy.keyvault.common.service.browser.BrowserExtensionService
import com.mahdiwafy.keyvault.feature.browserextension.ui.BrowserExtensionStore
import com.mahdiwafy.keyvault.feature.home.settings.KgAction
import com.mahdiwafy.keyvault.feature.home.settings.LocalSettingPaneComponents
import com.mahdiwafy.keyvault.feature.home.settings.browser.LocalBrowserExtensionSettingsState
import com.mahdiwafy.keyvault.feature.home.vault.component.ItemGroup
import com.mahdiwafy.keyvault.feature.navigation.LocalNavigationController
import com.mahdiwafy.keyvault.feature.navigation.NavigationIntent
import com.mahdiwafy.keyvault.platform.CurrentPlatform
import com.mahdiwafy.keyvault.platform.util.hasBrowser
import com.mahdiwafy.keyvault.res.Res
import com.mahdiwafy.keyvault.res.browser_store_chrome
import com.mahdiwafy.keyvault.res.browser_store_edge
import com.mahdiwafy.keyvault.res.browser_store_firefox
import com.mahdiwafy.keyvault.ui.icons.ChevronIcon
import com.mahdiwafy.keyvault.ui.icons.KeyVaultBrowserChrome
import com.mahdiwafy.keyvault.ui.icons.KeyVaultBrowserEdge
import com.mahdiwafy.keyvault.ui.icons.KeyVaultBrowserFirefox
import com.mahdiwafy.keyvault.ui.icons.KeyVaultWebsite
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import org.koin.core.scope.Scope

fun settingBrowserExtensionStoresProvider(
    koinScope: Scope,
) = browserExtensionSettingProvider {
    settingBrowserExtensionStoresProvider(
        browserExtensionService = koinScope.get(),
    )
}

/**
 * The extension store links shown below the enable switch on the browser
 * extension settings screen. Not searchable: the screen reads the stores.
 */
fun settingBrowserExtensionStoresProvider(
    browserExtensionService: BrowserExtensionService,
): SettingComponent {
    // Do not offer the links if there's nothing to open them in.
    if (!CurrentPlatform.hasBrowser()) {
        return flowOf(null)
    }

    return browserExtensionService.state
        .map { it.supported }
        .distinctUntilChanged()
        .map { supported ->
            if (!supported) {
                return@map null
            }
            SettingIi(
                platformClasses = browserExtensionPlatformClasses,
            ) {
                SettingBrowserExtensionStores()
            }
        }
}

@Composable
private fun SettingBrowserExtensionStores() {
    val stores = LocalBrowserExtensionSettingsState.current?.stores
        ?: BrowserExtensionStore.entries
    val navigationController by rememberUpdatedState(LocalNavigationController.current)
    ItemGroup {
        stores.forEach { store ->
            item(store) {
                LocalSettingPaneComponents.current.KgAction(
                    icon = store.icon(),
                    subIcon = Icons.Outlined.KeyVaultWebsite,
                    title = stringResource(store.titleRes()),
                    trailing = {
                        ChevronIcon()
                    },
                    onClick = {
                        val intent = NavigationIntent.NavigateToBrowser(
                            url = store.url,
                        )
                        navigationController.queue(intent)
                    },
                )
            }
        }
    }
}

private val BrowserExtensionStore.url: String
    get() = when (this) {
        BrowserExtensionStore.CHROME_WEB_STORE -> URL_BROWSER_EXTENSION_CHROME
        BrowserExtensionStore.EDGE_ADD_ONS -> URL_BROWSER_EXTENSION_EDGE
        BrowserExtensionStore.FIREFOX_ADD_ONS -> URL_BROWSER_EXTENSION_FIREFOX
    }

private fun BrowserExtensionStore.icon(): ImageVector = when (this) {
    BrowserExtensionStore.CHROME_WEB_STORE -> Icons.Outlined.KeyVaultBrowserChrome
    BrowserExtensionStore.EDGE_ADD_ONS -> Icons.Outlined.KeyVaultBrowserEdge
    BrowserExtensionStore.FIREFOX_ADD_ONS -> Icons.Outlined.KeyVaultBrowserFirefox
}

private fun BrowserExtensionStore.titleRes(): StringResource = when (this) {
    BrowserExtensionStore.CHROME_WEB_STORE -> Res.string.browser_store_chrome
    BrowserExtensionStore.EDGE_ADD_ONS -> Res.string.browser_store_edge
    BrowserExtensionStore.FIREFOX_ADD_ONS -> Res.string.browser_store_firefox
}
