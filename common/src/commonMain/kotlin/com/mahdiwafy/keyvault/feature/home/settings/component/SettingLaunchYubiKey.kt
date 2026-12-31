package com.mahdiwafy.keyvault.feature.home.settings.component

import androidx.compose.material.icons.Icons
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import com.mahdiwafy.keyvault.feature.home.settings.KgAction
import com.mahdiwafy.keyvault.feature.home.settings.LocalSettingPaneComponents
import com.mahdiwafy.keyvault.feature.navigation.LocalNavigationController
import com.mahdiwafy.keyvault.feature.navigation.NavigationIntent
import com.mahdiwafy.keyvault.feature.yubikey.YubiRoute
import com.mahdiwafy.keyvault.platform.util.isRelease
import com.mahdiwafy.keyvault.ui.icons.KeyVaultYubiKey
import kotlinx.coroutines.flow.flow
import org.koin.core.scope.Scope

fun settingLaunchYubiKey(
    koinScope: Scope,
) = settingLaunchYubiKey()

fun settingLaunchYubiKey(): SettingComponent = flow {
    val component = if (!isRelease) {
        SettingIi {
            val navigationController by rememberUpdatedState(LocalNavigationController.current)
            SettingLaunchYubiKey(
                onClick = {
                    val intent = NavigationIntent.NavigateToRoute(
                        route = YubiRoute,
                    )
                    navigationController.queue(intent)
                },
            )
        }
    } else {
        null
    }
    emit(component)
}

@Composable
private fun SettingLaunchYubiKey(
    onClick: (() -> Unit),
) {
    LocalSettingPaneComponents.current.KgAction(
        icon = Icons.Outlined.KeyVaultYubiKey,
        title = "YubiKey",
        onClick = onClick,
    )
}
