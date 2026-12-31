package com.mahdiwafy.keyvault.desktop.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.ApplicationScope
import androidx.compose.ui.window.WindowPosition
import androidx.compose.ui.window.rememberWindowState
import com.mahdiwafy.keyvault.AppMode
import com.mahdiwafy.keyvault.KeyVaultWindowEssentials
import com.mahdiwafy.keyvault.KeyVaultWindowScaffold
import com.mahdiwafy.keyvault.LocalAppMode
import com.mahdiwafy.keyvault.common.model.VaultState
import com.mahdiwafy.keyvault.feature.keyvault.AuthScreen
import com.mahdiwafy.keyvault.feature.keyvault.LocalAuthScreen
import com.mahdiwafy.keyvault.feature.keyvault.ManualAppScreen
import com.mahdiwafy.keyvault.feature.keyvault.ManualAppScreenOnCreate
import com.mahdiwafy.keyvault.feature.keyvault.ManualAppScreenOnLoading
import com.mahdiwafy.keyvault.feature.keyvault.ManualAppScreenOnMain
import com.mahdiwafy.keyvault.feature.keyvault.ManualAppScreenOnUnlock
import com.mahdiwafy.keyvault.feature.localization.TextHolder
import com.mahdiwafy.keyvault.feature.navigation.LocalNavigationStore
import com.mahdiwafy.keyvault.feature.navigation.NavigationHost
import com.mahdiwafy.keyvault.feature.navigation.NavigationStore
import com.mahdiwafy.keyvault.feature.navigation.requestExit
import com.mahdiwafy.keyvault.platform.lifecycle.LePlatformLifecycleProvider
import com.mahdiwafy.keyvault.res.Res
import com.mahdiwafy.keyvault.res.ic_keyvault
import com.mahdiwafy.keyvault.ui.theme.KeyVaultTheme
import kotlin.time.Instant
import org.jetbrains.compose.resources.painterResource

/**
 * The vault in the picking [mode] of a passkey request, in a request-owned window
 * independent of the main window. The window unlocks the vault first. Once the vault
 * is unlocked, it shows the loading screen until the request sets a [mode].
 *
 * @param requestId Identifies the request: the window and its navigation belong to it.
 * @param reason What the unlock screen names, such as the relying party.
 * @param footer Shown below the vault.
 */
@Composable
@Suppress("LongParameterList")
internal fun ApplicationScope.PasskeyVaultWindow(
    requestId: Any,
    title: String,
    reason: String,
    expiresAt: Instant?,
    mode: AppMode?,
    focusTag: String,
    processLifecycleProvider: LePlatformLifecycleProvider,
    onCancel: () -> Unit,
    footer: (@Composable () -> Unit)? = null,
) {
    VaultRequestWindow(
        requestId = requestId,
        title = title,
        reason = reason,
        expiresAt = expiresAt,
        focusTag = focusTag,
        processLifecycleProvider = processLifecycleProvider,
        onCancel = onCancel,
        footer = footer,
    ) { vault ->
        if (mode == null) {
            ManualAppScreenOnLoading()
        } else {
            key(requestId) {
                CompositionLocalProvider(LocalAppMode provides mode) {
                    ManualAppScreenOnMain(vault)
                }
            }
        }
    }
}

/**
 * A request-owned window independent of the main window. The window unlocks
 * the vault first, then shows the [main] content of the request.
 *
 * @param requestId Identifies the request: the window and its navigation belong to it.
 * @param reason What the unlock screen names, such as the relying party.
 * @param onShown Called once the window is on screen.
 * @param footer Shown below the vault.
 */
@Composable
@OptIn(ExperimentalComposeUiApi::class)
@Suppress("LongParameterList")
internal fun ApplicationScope.VaultRequestWindow(
    requestId: Any,
    title: String,
    reason: String,
    focusTag: String,
    processLifecycleProvider: LePlatformLifecycleProvider,
    onCancel: () -> Unit,
    expiresAt: Instant? = null,
    onShown: () -> Unit = {},
    footer: (@Composable () -> Unit)? = null,
    main: @Composable (VaultState.Main) -> Unit,
) {
    val navigationHost = remember(requestId) { NavigationHost() }
    val navigationStore = remember(requestId) { NavigationStore() }
    PopupComposeWindow(
        title = title,
        onCloseRequest = { navigationHost.requestExit(onCancel) },
        state = rememberWindowState(
            size = DpSize(480.dp, 640.dp),
            position = WindowPosition(Alignment.Center),
        ),
        icon = painterResource(Res.drawable.ic_keyvault),
        focusRequestKey = requestId,
        focusTag = focusTag,
        onKeyEvent = navigationHost::handleKeyEvent,
    ) {
        val currentOnShown by rememberUpdatedState(onShown)
        LaunchedEffect(requestId) {
            currentOnShown()
        }
        KeyVaultWindowEssentials(processLifecycleProvider = processLifecycleProvider, onMinimizeRequest = {}) {
            KeyVaultTheme {
                CompositionLocalProvider(
                    LocalNavigationStore provides navigationStore,
                    LocalAuthScreen provides AuthScreen(
                        reason = TextHolder.Value(reason),
                        style = AuthScreen.Style.DIALOG,
                        onCancel = onCancel,
                        expiresAt = expiresAt,
                    ),
                ) {
                    KeyVaultWindowScaffold(
                        navigationHost = navigationHost,
                        onRootPop = onCancel,
                    ) {
                        if (footer == null) {
                            VaultRequestAppScreen(main)
                        } else {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize(),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .weight(1f),
                                ) {
                                    VaultRequestAppScreen(main)
                                }
                                footer()
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun VaultRequestAppScreen(
    main: @Composable (VaultState.Main) -> Unit,
) {
    ManualAppScreen { vault ->
        when (vault) {
            is VaultState.Create -> ManualAppScreenOnCreate(vault)
            is VaultState.Unlock -> ManualAppScreenOnUnlock(vault)
            is VaultState.Loading -> ManualAppScreenOnLoading(vault)
            is VaultState.Main -> main(vault)
        }
    }
}
