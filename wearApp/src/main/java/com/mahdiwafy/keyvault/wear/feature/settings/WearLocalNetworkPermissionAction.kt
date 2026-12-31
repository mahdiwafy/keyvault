package com.mahdiwafy.keyvault.wear.feature.settings

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.wear.compose.material3.SurfaceTransformation
import com.mahdiwafy.keyvault.common.service.permission.PermissionState
import com.mahdiwafy.keyvault.feature.localization.wrap
import com.mahdiwafy.keyvault.feature.navigation.LocalNavigationController
import com.mahdiwafy.keyvault.feature.navigation.NavigationIntent
import com.mahdiwafy.keyvault.platform.LocalLeContext
import com.mahdiwafy.keyvault.res.Res
import com.mahdiwafy.keyvault.res.local_network_permission_banner_text
import com.mahdiwafy.keyvault.res.local_network_permission_banner_title
import com.mahdiwafy.keyvault.res.local_network_permission_open_settings_action
import com.mahdiwafy.keyvault.ui.FlatItemAction
import com.mahdiwafy.keyvault.wear.feature.picker.WearPickerRoute
import com.mahdiwafy.keyvault.wear.ui.WearListAction
import org.jetbrains.compose.resources.stringResource

@Composable
fun WearLocalNetworkPermissionAction(
    modifier: Modifier = Modifier,
    permission: PermissionState.Declined,
    transformation: SurfaceTransformation,
) {
    val context = LocalLeContext
    val controller = LocalNavigationController.current
    val title = stringResource(Res.string.local_network_permission_banner_title)
    WearListAction(
        modifier = modifier,
        title = title,
        text = stringResource(Res.string.local_network_permission_banner_text),
        transformation = transformation,
        onClick = {
            controller.queue(
                NavigationIntent.NavigateToRoute(
                    WearPickerRoute(
                        title = title,
                        actions = listOf(
                            FlatItemAction(
                                title = Res.string.local_network_permission_banner_title.wrap(),
                                onClick = { permission.ask(context) },
                            ),
                            FlatItemAction(
                                title = Res.string.local_network_permission_open_settings_action.wrap(),
                                onClick = { permission.openSettings(context) },
                            ),
                        ),
                    ),
                ),
            )
        },
    )
}
