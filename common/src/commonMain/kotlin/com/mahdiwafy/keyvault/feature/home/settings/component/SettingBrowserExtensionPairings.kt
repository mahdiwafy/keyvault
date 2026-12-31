package com.mahdiwafy.keyvault.feature.home.settings.component

import androidx.compose.foundation.layout.Column
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import com.mahdiwafy.keyvault.common.service.browser.BrowserExtensionService
import com.mahdiwafy.keyvault.common.service.browser.BrowserPairing
import com.mahdiwafy.keyvault.common.usecase.DateFormatter
import com.mahdiwafy.keyvault.feature.browserextension.ui.BrowserExtensionSettingsState
import com.mahdiwafy.keyvault.feature.confirmation.ConfirmationResult
import com.mahdiwafy.keyvault.feature.confirmation.ConfirmationRoute
import com.mahdiwafy.keyvault.feature.confirmation.ConfirmationRouteFactory
import com.mahdiwafy.keyvault.feature.confirmation.registerRouteResultReceiver
import com.mahdiwafy.keyvault.feature.home.settings.LocalSettingPaneComponents
import com.mahdiwafy.keyvault.feature.home.settings.browser.LocalBrowserExtensionSettingsState
import com.mahdiwafy.keyvault.feature.home.vault.component.ItemGroup
import com.mahdiwafy.keyvault.feature.localization.wrap
import com.mahdiwafy.keyvault.feature.navigation.LocalNavigationController
import com.mahdiwafy.keyvault.feature.navigation.NavigationIntent
import com.mahdiwafy.keyvault.res.Res
import com.mahdiwafy.keyvault.res.browser_extension_approval_pair_name_label
import com.mahdiwafy.keyvault.res.browser_extension_pairing_conflict
import com.mahdiwafy.keyvault.res.browser_extension_pairing_connected
import com.mahdiwafy.keyvault.res.browser_extension_pairing_last_used_at
import com.mahdiwafy.keyvault.res.browser_extension_pairing_missing_key
import com.mahdiwafy.keyvault.res.browser_extension_pairing_paired_at
import com.mahdiwafy.keyvault.res.browser_extension_pairing_pending
import com.mahdiwafy.keyvault.res.browser_extension_pairing_remove_text
import com.mahdiwafy.keyvault.res.browser_extension_pairing_remove_title
import com.mahdiwafy.keyvault.res.browser_extension_pairings_error
import com.mahdiwafy.keyvault.res.remove
import com.mahdiwafy.keyvault.res.rename
import com.mahdiwafy.keyvault.ui.FlatItemAction
import com.mahdiwafy.keyvault.ui.FlatSimpleNote
import com.mahdiwafy.keyvault.ui.SimpleNote
import com.mahdiwafy.keyvault.ui.buildContextItems
import com.mahdiwafy.keyvault.ui.icons.icon
import com.mahdiwafy.keyvault.ui.theme.ok
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import org.jetbrains.compose.resources.stringResource
import org.koin.core.scope.Scope

private const val PAIRING_NAME_ITEM_KEY = "name"

fun settingBrowserExtensionPairingsProvider(
    koinScope: Scope,
) = browserExtensionSettingProvider {
    settingBrowserExtensionPairingsProvider(
        browserExtensionService = koinScope.get(),
        dateFormatter = koinScope.get(),
        confirmationRouteFactory = koinScope.get(),
    )
}

/**
 * The paired browsers, on the browser extension settings screen only.
 * Hidden while there are no paired browsers. Not searchable: the screen
 * reads them.
 */
fun settingBrowserExtensionPairingsProvider(
    browserExtensionService: BrowserExtensionService,
    dateFormatter: DateFormatter,
    confirmationRouteFactory: ConfirmationRouteFactory,
): SettingComponent = browserExtensionService.state
    .map { state -> state.supported && state.pairings.isNotEmpty() }
    .distinctUntilChanged()
    .map { show ->
        if (!show) {
            return@map null
        }
        SettingIi(
            platformClasses = browserExtensionPlatformClasses,
        ) {
            SettingBrowserExtensionPairings(
                dateFormatter = dateFormatter,
                confirmationRouteFactory = confirmationRouteFactory,
            )
        }
    }

@Composable
private fun SettingBrowserExtensionPairings(
    dateFormatter: DateFormatter,
    confirmationRouteFactory: ConfirmationRouteFactory,
) {
    val state = LocalBrowserExtensionSettingsState.current
        ?: return
    if (state.pairings.isEmpty()) {
        return
    }
    Column {
        ItemGroup {
            state.pairings.forEach { pairing ->
                item(pairing.id) {
                    SettingBrowserExtensionPairing(
                        pairing = pairing,
                        dateFormatter = dateFormatter,
                        confirmationRouteFactory = confirmationRouteFactory,
                    )
                }
            }
        }
        if (state.pairingFailed) {
            FlatSimpleNote(
                type = SimpleNote.Type.ERROR,
                text = stringResource(Res.string.browser_extension_pairings_error),
            )
        }
    }
}

@Composable
private fun SettingBrowserExtensionPairing(
    pairing: BrowserExtensionSettingsState.Pairing,
    dateFormatter: DateFormatter,
    confirmationRouteFactory: ConfirmationRouteFactory,
) {
    val navigationController by rememberUpdatedState(LocalNavigationController.current)
    // The state may change while a dialog is open. A dialog acts
    // only on the pairing it was opened for.
    val updatedPairing by rememberUpdatedState(pairing)

    val nameLabel = stringResource(Res.string.browser_extension_approval_pair_name_label)
    val renameTitle = stringResource(Res.string.rename)
    val removeTitle = stringResource(Res.string.browser_extension_pairing_remove_title)
    val removeText = stringResource(Res.string.browser_extension_pairing_remove_text, pairing.name)
    val onRename = pairing.onRename?.let {
        // lambda
        {
            val intent = confirmationRouteFactory.renamePairingIntent(
                title = renameTitle,
                label = nameLabel,
                name = pairing.name,
            ) { name ->
                updatedPairing.takeIf { it.id == pairing.id }?.onRename?.invoke(name)
            }
            navigationController.queue(intent)
        }
    }
    val onRemove = pairing.onRemove?.let {
        // lambda
        {
            val intent = confirmationRouteFactory.removePairingIntent(
                title = removeTitle,
                message = removeText,
            ) {
                updatedPairing.takeIf { it.id == pairing.id }?.onRemove?.invoke()
            }
            navigationController.queue(intent)
        }
    }
    LocalSettingPaneComponents.current.KgPicker(
        icon = Icons.Outlined.Language,
        title = {
            Text(pairing.name)
        },
        titleText = pairing.name,
        text = {
            SettingBrowserExtensionPairingDetails(pairing, dateFormatter)
        },
        trailing = if (pairing.connected) {
            // composable
            {
                Text(
                    text = stringResource(Res.string.browser_extension_pairing_connected),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.ok,
                )
            }
        } else {
            null
        },
        dropdown = pairingDropdown(
            id = pairing.id,
            onRename = onRename,
            onRemove = onRemove,
        ),
    )
}

@Composable
private fun SettingBrowserExtensionPairingDetails(
    pairing: BrowserExtensionSettingsState.Pairing,
    dateFormatter: DateFormatter,
) {
    val notice = when (pairing.recovery) {
        BrowserPairing.Recovery.CONFLICT -> Res.string.browser_extension_pairing_conflict
        BrowserPairing.Recovery.PENDING -> Res.string.browser_extension_pairing_pending
        BrowserPairing.Recovery.MISSING_KEY -> Res.string.browser_extension_pairing_missing_key
        null -> null
    }
    if (notice != null) {
        Text(stringResource(notice))
        return
    }
    Column {
        Text(
            stringResource(
                Res.string.browser_extension_pairing_paired_at,
                dateFormatter.formatDate(pairing.createdAt),
            ),
        )
        Text(
            stringResource(
                Res.string.browser_extension_pairing_last_used_at,
                dateFormatter.formatDate(pairing.lastUsedAt),
            ),
        )
    }
}

private fun pairingDropdown(
    id: String,
    onRename: (() -> Unit)?,
    onRemove: (() -> Unit)?,
) = buildContextItems {
    section {
        if (onRename != null) {
            this += FlatItemAction(
                id = "settings.browserExtension.pairing.$id.rename",
                icon = Icons.Outlined.Edit,
                title = Res.string.rename.wrap(),
                onClick = onRename,
            )
        }
        if (onRemove != null) {
            this += FlatItemAction(
                id = "settings.browserExtension.pairing.$id.remove",
                icon = Icons.Outlined.Delete,
                title = Res.string.remove.wrap(),
                danger = true,
                onClick = onRemove,
            )
        }
    }
}

/** Asks for the new name of a pairing. */
private fun ConfirmationRouteFactory.renamePairingIntent(
    title: String,
    label: String,
    name: String,
    onRename: (String) -> Unit,
): NavigationIntent {
    val route = registerRouteResultReceiver(
        args = ConfirmationRoute.Args(
            icon = icon(Icons.Outlined.Edit),
            title = title,
            items = listOf(
                ConfirmationRoute.Args.Item.StringItem(
                    key = PAIRING_NAME_ITEM_KEY,
                    value = name,
                    title = label,
                    canBeEmpty = false,
                ),
            ),
        ),
    ) { result ->
        val newName = (result as? ConfirmationResult.Confirm)
            ?.data
            ?.get(PAIRING_NAME_ITEM_KEY) as? String
        if (newName != null) {
            onRename(newName)
        }
    }
    return NavigationIntent.NavigateToRoute(route)
}

/** Asks to confirm removing a pairing. */
private fun ConfirmationRouteFactory.removePairingIntent(
    title: String,
    message: String,
    onRemove: () -> Unit,
): NavigationIntent {
    val route = registerRouteResultReceiver(
        args = ConfirmationRoute.Args(
            icon = icon(Icons.Outlined.Delete),
            title = title,
            message = message,
        ),
    ) { result ->
        if (result is ConfirmationResult.Confirm) {
            onRemove()
        }
    }
    return NavigationIntent.NavigateToRoute(route)
}
