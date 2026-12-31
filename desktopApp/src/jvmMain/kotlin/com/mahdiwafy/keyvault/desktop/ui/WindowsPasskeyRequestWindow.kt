package com.mahdiwafy.keyvault.desktop.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.window.ApplicationScope
import com.mahdiwafy.keyvault.common.io.launchIn
import com.mahdiwafy.keyvault.common.service.passkey.WindowsPasskeyService
import com.mahdiwafy.keyvault.platform.lifecycle.LePlatformLifecycleProvider
import com.mahdiwafy.keyvault.res.Res
import com.mahdiwafy.keyvault.res.passkeys
import kotlinx.coroutines.GlobalScope
import org.jetbrains.compose.resources.stringResource

/** Reads the request state here, so its transitions do not recompose the whole application. */
@Composable
internal fun ApplicationScope.WindowsPasskeyRequestHost(
    service: WindowsPasskeyService,
    processLifecycleProvider: LePlatformLifecycleProvider,
) {
    val state = service.ui.collectAsState().value ?: return
    // Existing vault/unlock screens run in a request-owned window, independently of the main window.
    PasskeyVaultWindow(
        requestId = state.request.id,
        title = stringResource(Res.string.passkeys),
        reason = state.request.rpId,
        expiresAt = state.expiresAt,
        mode = state.mode,
        focusTag = "WindowsPasskeys",
        processLifecycleProvider = processLifecycleProvider,
        onCancel = { service.cancel(state.request.id).launchIn(GlobalScope) },
    )
}
