package com.mahdiwafy.keyvault.feature.permissions

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import com.mahdiwafy.keyvault.common.service.permission.Permission
import com.mahdiwafy.keyvault.common.service.permission.PermissionService
import com.mahdiwafy.keyvault.common.service.permission.PermissionState
import com.mahdiwafy.keyvault.common.usecase.GetLocalNetworkAccessHint
import com.mahdiwafy.keyvault.platform.LocalLeContext
import com.mahdiwafy.keyvault.res.Res
import com.mahdiwafy.keyvault.res.local_network_permission_banner_text
import com.mahdiwafy.keyvault.res.local_network_permission_banner_title
import com.mahdiwafy.keyvault.res.local_network_permission_open_settings_action
import com.mahdiwafy.keyvault.ui.FlatSimpleNote
import com.mahdiwafy.keyvault.ui.SimpleNote
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.koinInject

@Composable
fun rememberLocalNetworkPermission(): PermissionState.Declined? {
    val service = koinInject<PermissionService>()
    val state by remember(service) {
        service.getState(Permission.LOCAL_NETWORK)
    }.collectAsState(initial = PermissionState.Granted)
    return state as? PermissionState.Declined
}

@Composable
fun rememberLocalNetworkPermissionHint(): PermissionState.Declined? {
    val permission = rememberLocalNetworkPermission() ?: return null
    val getHint = koinInject<GetLocalNetworkAccessHint>()
    val showHint by remember(getHint) { getHint() }.collectAsState(initial = false)
    return permission.takeIf { showHint }
}

/** An optional permission action: public servers remain usable without LAN access. */
@Composable
fun LocalNetworkPermissionNote(
    modifier: Modifier = Modifier,
    permission: PermissionState.Declined,
) {
    val context = LocalLeContext
    FlatSimpleNote(
        modifier = modifier,
        type = SimpleNote.Type.INFO,
        title = stringResource(Res.string.local_network_permission_banner_title),
        text = stringResource(Res.string.local_network_permission_banner_text),
        onClick = { permission.ask(context) },
        trailing = {
            IconButton(onClick = { permission.openSettings(context) }) {
                Icon(
                    imageVector = Icons.Outlined.Settings,
                    contentDescription = stringResource(Res.string.local_network_permission_open_settings_action),
                )
            }
        },
    )
}
