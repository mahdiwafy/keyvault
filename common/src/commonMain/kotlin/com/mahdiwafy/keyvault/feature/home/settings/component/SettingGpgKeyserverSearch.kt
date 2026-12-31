package com.mahdiwafy.keyvault.feature.home.settings.component

import androidx.compose.material.icons.Icons
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import com.mahdiwafy.keyvault.feature.gpgagent.keyserver.search.GpgKeyserverSearchRoute
import com.mahdiwafy.keyvault.feature.home.settings.LocalSettingPaneComponents
import com.mahdiwafy.keyvault.feature.navigation.LocalNavigationController
import com.mahdiwafy.keyvault.feature.navigation.NavigationIntent
import com.mahdiwafy.keyvault.platform.Platform
import com.mahdiwafy.keyvault.res.*
import com.mahdiwafy.keyvault.res.Res
import com.mahdiwafy.keyvault.ui.icons.ChevronIcon
import com.mahdiwafy.keyvault.ui.icons.KeyVaultGpgSearch
import kotlinx.coroutines.flow.flowOf
import org.jetbrains.compose.resources.stringResource
import org.koin.core.scope.Scope

fun settingGpgKeyserverSearchProvider(
    koinScope: Scope,
) = settingGpgKeyserverSearchProvider()

fun settingGpgKeyserverSearchProvider(): SettingComponent = flowOf(
    SettingIi(
        platformClasses = listOf(
            Platform.Mobile.Android::class,
            Platform.Desktop.Linux::class,
            Platform.Desktop.MacOS::class,
            Platform.Desktop.Windows::class,
            Platform.Desktop.Other::class,
        ),
        search = SettingIi.Search(
            group = "security",
            tokens = listOf(
                "gpg",
                "gnupg",
                "keyserver",
                "public",
                "key",
                "keys",
                "search",
                "openpgp",
                "hkp",
                "vks",
            ),
        ),
    ) {
        val navigationController by rememberUpdatedState(LocalNavigationController.current)
        SettingGpgKeyserverSearch(
            onClick = {
                val intent = NavigationIntent.NavigateToRoute(
                    route = GpgKeyserverSearchRoute,
                )
                navigationController.queue(intent)
            },
        )
    },
)

@Composable
private fun SettingGpgKeyserverSearch(
    onClick: (() -> Unit)?,
) {
    LocalSettingPaneComponents.current.KgAction(
        icon = Icons.Outlined.KeyVaultGpgSearch,
        title = {
            Text(
                text = stringResource(Res.string.pref_item_gpg_keyserver_search_title),
            )
        },
        trailing = {
            ChevronIcon()
        },
        onClick = onClick,
    )
}
