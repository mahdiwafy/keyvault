package com.mahdiwafy.keyvault.feature.home.settings.component

import com.mahdiwafy.keyvault.URL_PLAY_STORE
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.StarRate
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import com.mahdiwafy.keyvault.feature.home.settings.KgAction
import com.mahdiwafy.keyvault.feature.home.settings.LocalSettingPaneComponents
import com.mahdiwafy.keyvault.feature.navigation.LocalNavigationController
import com.mahdiwafy.keyvault.feature.navigation.NavigationIntent
import com.mahdiwafy.keyvault.platform.CurrentPlatform
import com.mahdiwafy.keyvault.platform.util.hasBrowser
import com.mahdiwafy.keyvault.res.*
import com.mahdiwafy.keyvault.res.Res
import com.mahdiwafy.keyvault.ui.icons.ChevronIcon
import kotlinx.coroutines.flow.flowOf
import org.jetbrains.compose.resources.stringResource
import org.koin.core.scope.Scope

fun settingRateAppProvider(
    koinScope: Scope,
) = settingRateAppProvider()

fun settingRateAppProvider(): SettingComponent = kotlin.run {
    // Do not render the field if there's nothing
    // to show its full content in.
    if (!CurrentPlatform.hasBrowser()) {
        return@run flowOf(null)
    }

    val item = SettingIi(
        search = SettingIi.Search(
            group = "about",
            tokens = listOf(
                "rate",
                "play",
                "google",
            ),
        ),
    ) {
        val navigationController by rememberUpdatedState(LocalNavigationController.current)
        SettingRateAppItem(
            onClick = {
                val intent = NavigationIntent.NavigateToBrowser(
                    url = URL_PLAY_STORE,
                )
                navigationController.queue(intent)
            },
        )
    }
    flowOf(item)
}

@Composable
fun SettingRateAppItem(
    onClick: (() -> Unit)?,
) {
    LocalSettingPaneComponents.current.KgAction(
        icon = Icons.Outlined.StarRate,
        trailing = {
            ChevronIcon()
        },
        title = stringResource(Res.string.pref_item_rate_on_play_store_title),
        onClick = onClick,
    )
}
