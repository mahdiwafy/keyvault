package com.mahdiwafy.keyvault.feature.home.settings.component

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Apps
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import com.mahdiwafy.keyvault.common.service.androidipc.AndroidIpcRegistrationService
import com.mahdiwafy.keyvault.feature.androidipc.ConnectedCryptoAppsRoute
import com.mahdiwafy.keyvault.feature.home.settings.LocalSettingPaneComponents
import com.mahdiwafy.keyvault.feature.navigation.LocalNavigationController
import com.mahdiwafy.keyvault.feature.navigation.NavigationIntent
import com.mahdiwafy.keyvault.platform.Platform
import com.mahdiwafy.keyvault.res.Res
import com.mahdiwafy.keyvault.res.connected_crypto_apps_summary
import com.mahdiwafy.keyvault.res.connected_crypto_apps_title
import com.mahdiwafy.keyvault.ui.icons.ChevronIcon
import kotlinx.coroutines.flow.map
import org.jetbrains.compose.resources.stringResource
import org.koin.core.scope.Scope

fun settingConnectedAppsProvider(
    koinScope: Scope,
): SettingComponent {
    val registrations = koinScope.get<AndroidIpcRegistrationService>()
    return registrations.registrations().map { apps ->
        SettingIi(
            platformClasses = listOf(Platform.Mobile.Android::class),
            search = SettingIi.Search(
                group = "security",
                tokens = listOf("openpgp", "gpg", "ssh", "apps"),
            ),
        ) {
            val navigationController by rememberUpdatedState(LocalNavigationController.current)
            SettingConnectedApps(
                count = apps.size,
                onClick = {
                    val intent = NavigationIntent.NavigateToRoute(ConnectedCryptoAppsRoute)
                    navigationController.queue(intent)
                },
            )
        }
    }
}

@Composable
private fun SettingConnectedApps(
    count: Int,
    onClick: () -> Unit,
) {
    LocalSettingPaneComponents.current.KgAction(
        icon = Icons.Outlined.Apps,
        badge = count.toString()
            .takeIf { count > 0 },
        title = {
            Text(
                text = stringResource(Res.string.connected_crypto_apps_title),
            )
        },
        text = {
            Text(
                text = stringResource(Res.string.connected_crypto_apps_summary),
            )
        },
        trailing = {
            ChevronIcon()
        },
        onClick = onClick,
    )
}
