package com.mahdiwafy.keyvault.feature.home.settings.component

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.LocalMinimumInteractiveComponentSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import arrow.core.partially1
import com.mahdiwafy.keyvault.common.io.launchIn
import com.mahdiwafy.keyvault.common.usecase.GetWebsiteIcons
import com.mahdiwafy.keyvault.common.usecase.PutWebsiteIcons
import com.mahdiwafy.keyvault.common.usecase.WindowCoroutineScope
import com.mahdiwafy.keyvault.feature.home.settings.KgSwitch
import com.mahdiwafy.keyvault.feature.home.settings.LocalSettingPaneComponents
import com.mahdiwafy.keyvault.feature.home.vault.component.FlatItemLayoutExpressive
import com.mahdiwafy.keyvault.feature.navigation.LocalNavigationController
import com.mahdiwafy.keyvault.feature.navigation.NavigationIntent
import com.mahdiwafy.keyvault.platform.CurrentPlatform
import com.mahdiwafy.keyvault.platform.util.hasBrowser
import com.mahdiwafy.keyvault.res.*
import com.mahdiwafy.keyvault.res.Res
import com.mahdiwafy.keyvault.ui.FlatItemLayout
import com.mahdiwafy.keyvault.ui.FlatItemTextContent
import com.mahdiwafy.keyvault.ui.MediumEmphasisAlpha
import com.mahdiwafy.keyvault.ui.icons.KeyVaultWebsite
import com.mahdiwafy.keyvault.ui.icons.icon
import com.mahdiwafy.keyvault.ui.theme.combineAlpha
import kotlinx.coroutines.flow.map
import org.jetbrains.compose.resources.stringResource
import org.koin.core.scope.Scope

fun settingWebsiteIconsProvider(
    koinScope: Scope,
) = settingWebsiteIconsProvider(
    getWebsiteIcons = koinScope.get(),
    putWebsiteIcons = koinScope.get(),
    windowCoroutineScope = koinScope.get(),
)

fun settingWebsiteIconsProvider(
    getWebsiteIcons: GetWebsiteIcons,
    putWebsiteIcons: PutWebsiteIcons,
    windowCoroutineScope: WindowCoroutineScope,
): SettingComponent = getWebsiteIcons().map { websiteIcons ->
    val onCheckedChange = { shouldWebsiteIcons: Boolean ->
        putWebsiteIcons(shouldWebsiteIcons)
            .launchIn(windowCoroutineScope)
        Unit
    }

    SettingIi(
        search = SettingIi.Search(
            group = "icon",
            tokens = listOf(
                "icon",
                "website",
            ),
        ),
    ) {
        val navigationController by rememberUpdatedState(LocalNavigationController.current)
        val hasBrowser = CurrentPlatform
            .hasBrowser()
        SettingWebsiteIcons(
            checked = websiteIcons,
            onCheckedChange = onCheckedChange,
            onLearnMore = if (hasBrowser) {
                // lambda
                {
                    val intent = NavigationIntent.NavigateToBrowser(
                        url = "https://bitwarden.com/help/website-icons/",
                    )
                    navigationController.queue(intent)
                }
            } else {
                null
            },
        )
    }
}

@Composable
private fun SettingWebsiteIcons(
    checked: Boolean,
    onCheckedChange: ((Boolean) -> Unit)?,
    onLearnMore: (() -> Unit)?,
) {
    LocalSettingPaneComponents.current.KgSwitch(
        icon = Icons.Outlined.KeyVaultWebsite,
        title = stringResource(Res.string.pref_item_load_website_icons_title),
        text = stringResource(Res.string.pref_item_load_website_icons_text),
        footer = if (onLearnMore != null) {
            // composable
            {
                TextButton(
                    modifier = Modifier
                        .padding(
                            horizontal = getSettingsButtonStartPadding(),
                            vertical = 4.dp,
                        ),
                    onClick = {
                        onLearnMore()
                    },
                ) {
                    Text(
                        text = stringResource(Res.string.learn_more),
                    )
                }
            }
        } else {
            null
        },
        checked = checked,
        onCheckedChange = onCheckedChange,
    )
}
