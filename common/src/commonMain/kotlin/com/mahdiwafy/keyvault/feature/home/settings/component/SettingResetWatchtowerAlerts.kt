package com.mahdiwafy.keyvault.feature.home.settings.component

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Security
import androidx.compose.runtime.Composable
import com.mahdiwafy.keyvault.common.io.launchIn
import com.mahdiwafy.keyvault.common.usecase.MarkAllWatchtowerAlertAsNotRead
import com.mahdiwafy.keyvault.common.usecase.ResetAllWatchtowerAlert
import com.mahdiwafy.keyvault.common.usecase.WindowCoroutineScope
import com.mahdiwafy.keyvault.feature.home.settings.KgAction
import com.mahdiwafy.keyvault.feature.home.settings.LocalSettingPaneComponents
import com.mahdiwafy.keyvault.platform.util.isRelease
import kotlinx.coroutines.flow.flow
import org.koin.core.scope.Scope

fun settingResetWatchtowerAlerts(
    koinScope: Scope,
) = settingResetWatchtowerAlerts(
    resetAllWatchtowerAlert = koinScope.get(),
    windowCoroutineScope = koinScope.get(),
)

fun settingResetWatchtowerAlerts(
    resetAllWatchtowerAlert: ResetAllWatchtowerAlert,
    windowCoroutineScope: WindowCoroutineScope,
): SettingComponent = flow {
    val component = if (!isRelease) {
        SettingIi {
            SettingResetWatchtowerAlerts(
                onClick = {
                    resetAllWatchtowerAlert()
                        .launchIn(windowCoroutineScope)
                },
            )
        }
    } else {
        null
    }
    emit(component)
}

@Composable
private fun SettingResetWatchtowerAlerts(
    onClick: (() -> Unit),
) {
    LocalSettingPaneComponents.current.KgAction(
        icon = Icons.Outlined.Security,
        subIcon = Icons.Outlined.Refresh,
        title = "Reset watchtower alerts",
        onClick = onClick,
    )
}
