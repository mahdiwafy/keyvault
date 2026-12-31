package com.mahdiwafy.keyvault.feature.home.settings.component

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.OpenInBrowser
import androidx.compose.runtime.Composable
import com.mahdiwafy.keyvault.common.io.launchIn
import com.mahdiwafy.keyvault.common.usecase.GetUseExternalBrowser
import com.mahdiwafy.keyvault.common.usecase.PutUseExternalBrowser
import com.mahdiwafy.keyvault.common.usecase.WindowCoroutineScope
import com.mahdiwafy.keyvault.feature.home.settings.KgSwitch
import com.mahdiwafy.keyvault.feature.home.settings.LocalSettingPaneComponents
import com.mahdiwafy.keyvault.platform.CurrentPlatform
import com.mahdiwafy.keyvault.platform.Platform
import com.mahdiwafy.keyvault.platform.util.hasBrowser
import com.mahdiwafy.keyvault.res.*
import com.mahdiwafy.keyvault.res.Res
import kotlinx.coroutines.flow.map
import org.jetbrains.compose.resources.stringResource
import org.koin.core.scope.Scope

fun settingUseExternalBrowserProvider(
    koinScope: Scope,
) = settingUseExternalBrowserProvider(
    getUseExternalBrowser = koinScope.get(),
    putUseExternalBrowser = koinScope.get(),
    windowCoroutineScope = koinScope.get(),
)

fun settingUseExternalBrowserProvider(
    getUseExternalBrowser: GetUseExternalBrowser,
    putUseExternalBrowser: PutUseExternalBrowser,
    windowCoroutineScope: WindowCoroutineScope,
): SettingComponent = getUseExternalBrowser().map { useExternalBrowser ->    // Screen size is too small for the feature
    if (!CurrentPlatform.hasBrowser()) {
        return@map null
    }

    val onCheckedChange = { shouldUseExternalBrowser: Boolean ->
        putUseExternalBrowser(shouldUseExternalBrowser)
            .launchIn(windowCoroutineScope)
        Unit
    }

    if (CurrentPlatform is Platform.Mobile) {
        SettingIi(
            search = SettingIi.Search(
                group = "ux",
                tokens = listOf(
                    "browser",
                    "links",
                    "chrome",
                    "tabs",
                ),
            ),
        ) {
            SettingUseExternalBrowser(
                checked = useExternalBrowser,
                onCheckedChange = onCheckedChange,
            )
        }
    } else {
        null
    }
}

@Composable
private fun SettingUseExternalBrowser(
    checked: Boolean,
    onCheckedChange: ((Boolean) -> Unit)?,
) {
    LocalSettingPaneComponents.current.KgSwitch(
        icon = Icons.Outlined.OpenInBrowser,
        title = stringResource(Res.string.pref_item_open_links_in_external_browser_title),
        checked = checked,
        onCheckedChange = onCheckedChange,
    )
}
