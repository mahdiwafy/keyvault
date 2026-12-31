package com.mahdiwafy.keyvault.feature.qr

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Camera
import androidx.compose.material.icons.outlined.FileUpload
import androidx.compose.material.icons.outlined.QrCodeScanner
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import com.mahdiwafy.keyvault.feature.localization.wrap
import com.mahdiwafy.keyvault.feature.navigation.LocalNavigationController
import com.mahdiwafy.keyvault.feature.navigation.NavigationIntent
import com.mahdiwafy.keyvault.feature.navigation.registerRouteResultReceiver
import com.mahdiwafy.keyvault.res.*
import com.mahdiwafy.keyvault.res.Res
import com.mahdiwafy.keyvault.ui.DropdownMenuItemFlat
import com.mahdiwafy.keyvault.ui.FlatItemAction
import com.mahdiwafy.keyvault.ui.KeyVaultDropdownMenu
import com.mahdiwafy.keyvault.ui.ContextItem
import com.mahdiwafy.keyvault.ui.buildContextItems
import com.mahdiwafy.keyvault.ui.icons.icon
import kotlinx.collections.immutable.PersistentList
import org.koin.compose.currentKoinScope

@Composable
fun ScanQrButton(
    onValueChange: ((String) -> Unit)? = null,
) {
    val actions = rememberScanQrActions(
        onValueChange = onValueChange,
    )

    var isContentDropdownExpanded by remember { mutableStateOf(false) }
    IconButton(
        enabled = onValueChange != null,
        onClick = {
            isContentDropdownExpanded = !isContentDropdownExpanded
        },
    ) {
        Icon(
            imageVector = Icons.Outlined.QrCodeScanner,
            contentDescription = null,
        )

        // Inject the dropdown popup to the bottom of the
        // content.
        val onDismissRequest = {
            isContentDropdownExpanded = false
        }
        KeyVaultDropdownMenu(
            expanded = isContentDropdownExpanded,
            onDismissRequest = onDismissRequest,
        ) {
            actions.forEach { action ->
                DropdownMenuItemFlat(
                    action = action,
                )
            }
        }
    }
}

/**
 * The ways to read a QR code on this platform: from an image
 * file and with the camera. Each read value goes to [onValueChange].
 */
@Composable
fun rememberScanQrActions(
    onValueChange: ((String) -> Unit)?,
): PersistentList<ContextItem> {
    // A lambda to call to load the QR code
    // from a file.
    val onSelectFile = run {
        val loadQrState = produceLoadQrStateWithEffects(
            onValueChange = onValueChange,
        )
        loadQrState?.onSelectFile
    }

    val updatedOnValueChange by rememberUpdatedState(onValueChange)
    val controller by rememberUpdatedState(LocalNavigationController.current)
    val scanQrRouteFactory = currentKoinScope().getOrNull<ScanQrRouteFactory>()
    val onScan = remember(scanQrRouteFactory) {
        scanQrRouteFactory?.let { routeFactory ->
            {
                val route = registerRouteResultReceiver(routeFactory.create()) { rawValue ->
                    controller.queue(NavigationIntent.Pop)
                    // feed the result back
                    updatedOnValueChange?.invoke(rawValue)
                }
                val intent = NavigationIntent.NavigateToRoute(
                    route = route,
                )
                controller.queue(intent)
            }
        }
    }

    return remember(onSelectFile, onScan) {
        buildContextItems {
            if (onSelectFile != null) {
                this += FlatItemAction(
                    leading = icon(Icons.Outlined.FileUpload),
                    title = Res.string.scanqr_load_from_image.wrap(),
                    onClick = onSelectFile,
                )
            }
            if (onScan != null) {
                this += FlatItemAction(
                    leading = icon(Icons.Outlined.Camera),
                    title = Res.string.scanqr_title.wrap(),
                    onClick = onScan,
                )
            }
        }
    }
}
