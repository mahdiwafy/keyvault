package com.mahdiwafy.keyvault.feature.home.settings.component

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Apps
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import com.mahdiwafy.keyvault.common.model.ToastMessage
import com.mahdiwafy.keyvault.common.usecase.ShowMessage
import com.mahdiwafy.keyvault.feature.apppicker.AppPickerResult
import com.mahdiwafy.keyvault.feature.apppicker.AppPickerRoute
import com.mahdiwafy.keyvault.feature.home.settings.KgAction
import com.mahdiwafy.keyvault.feature.home.settings.LocalSettingPaneComponents
import com.mahdiwafy.keyvault.feature.navigation.LocalNavigationController
import com.mahdiwafy.keyvault.feature.navigation.NavigationIntent
import com.mahdiwafy.keyvault.feature.navigation.registerRouteResultReceiver
import com.mahdiwafy.keyvault.platform.util.isRelease
import kotlin.uuid.Uuid
import kotlinx.coroutines.flow.flow
import org.koin.core.scope.Scope

fun settingLaunchAppPicker(
    koinScope: Scope,
) = settingLaunchAppPicker(
    showMessage = koinScope.get(),
)

fun settingLaunchAppPicker(
    showMessage: ShowMessage,
): SettingComponent = flow {
    val component = if (!isRelease) {
        SettingIi {
            val navigationController by rememberUpdatedState(LocalNavigationController.current)
            SettingLaunchAppPicker(
                onClick = {
                    val route = registerRouteResultReceiver(AppPickerRoute) { result ->
                        if (result is AppPickerResult.Confirm) {
                            val model = ToastMessage(
                                title = result.uri,
                                text = Uuid.random().toString(),
                            )
                            showMessage.copy(model)
                        }
                    }
                    val intent = NavigationIntent.NavigateToRoute(
                        route = route,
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
private fun SettingLaunchAppPicker(
    onClick: (() -> Unit),
) {
    LocalSettingPaneComponents.current.KgAction(
        icon = Icons.Outlined.Apps,
        title = "App Picker",
        onClick = onClick,
    )
}
