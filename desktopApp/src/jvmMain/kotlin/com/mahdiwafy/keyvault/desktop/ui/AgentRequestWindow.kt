package com.mahdiwafy.keyvault.desktop.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.type
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.ApplicationScope
import androidx.compose.ui.window.WindowDecoration
import androidx.compose.ui.window.WindowPosition
import androidx.compose.ui.window.rememberWindowState
import com.mahdiwafy.keyvault.KeyVaultPopupScaffold
import com.mahdiwafy.keyvault.KeyVaultWindowEssentials
import com.mahdiwafy.keyvault.common.model.Loadable
import com.mahdiwafy.keyvault.common.service.agent.AgentPrompt
import com.mahdiwafy.keyvault.common.service.browser.BrowserOperation
import com.mahdiwafy.keyvault.common.model.VaultState
import com.mahdiwafy.keyvault.common.model.getOrNull
import com.mahdiwafy.keyvault.di.VaultSessionContent
import com.mahdiwafy.keyvault.feature.agent.AgentApprovalInputGuard
import com.mahdiwafy.keyvault.feature.agent.AgentRequestUiState
import com.mahdiwafy.keyvault.feature.agent.ProvideAgentApprovalInputGuard
import com.mahdiwafy.keyvault.feature.agent.agentApprovalInputGuard
import com.mahdiwafy.keyvault.feature.keyvault.AuthScreen
import com.mahdiwafy.keyvault.feature.keyvault.LocalAuthScreen
import com.mahdiwafy.keyvault.feature.keyvault.ManualAppScreen
import com.mahdiwafy.keyvault.feature.keyvault.ManualAppScreenOnCreate
import com.mahdiwafy.keyvault.feature.keyvault.ManualAppScreenOnLoading
import com.mahdiwafy.keyvault.feature.keyvault.ManualAppScreenOnUnlock
import com.mahdiwafy.keyvault.feature.localization.TextHolder
import com.mahdiwafy.keyvault.feature.navigation.keyboard.isPlainEscape
import com.mahdiwafy.keyvault.platform.lifecycle.LePlatformLifecycleProvider
import com.mahdiwafy.keyvault.res.Res
import com.mahdiwafy.keyvault.res.ic_keyvault
import com.mahdiwafy.keyvault.ui.theme.GlobalExpressive
import com.mahdiwafy.keyvault.ui.theme.KeyVaultTheme
import com.mahdiwafy.keyvault.ui.theme.LocalExpressive
import org.jetbrains.compose.resources.painterResource
import org.koin.compose.scope.UnboundKoinScope
import org.koin.core.scope.Scope

@OptIn(ExperimentalComposeUiApi::class)
@Composable
internal fun ApplicationScope.AgentRequestWindow(
    processLifecycleProvider: LePlatformLifecycleProvider,
    requestUiState: Loadable<AgentRequestUiState<AgentPrompt>>,
    title: String,
    authReason: TextHolder,
    focusTag: String,
    requestContent: @Composable (request: AgentPrompt, onDecision: (approved: Boolean, reason: String) -> Unit) -> Unit,
) {
    val updatedRequest by rememberUpdatedState(requestUiState)
    val onDeny: () -> Unit = {
        // Closing the window = deny.
        (updatedRequest as? Loadable.Ok)
            ?.value
            ?.onDecision
            ?.invoke(false, "window_closed")
    }
    val focusRequestKey = (requestUiState as? Loadable.Ok)
        ?.value
        ?.id
    val guard = remember { AgentApprovalInputGuard() }
    // A key or click meant for another app must not deny the request,
    // so Escape and the unlock screen's Cancel wait for the guard.
    val onGuardedDeny: () -> Unit = {
        if (guard.armed) onDeny()
    }
    PopupComposeWindow(
        // Closing the window is a deliberate OS action, so it denies at once.
        onCloseRequest = onDeny,
        onPreviewKeyEvent = { event ->
            if (event.type == KeyEventType.KeyDown) guard.onInput()
            false
        },
        onKeyEvent = { event ->
            if (event.isPlainEscape) {
                onGuardedDeny()
                true
            } else false
        },
        title = title,
        state = rememberWindowState(
            size = DpSize(320.dp, 420.dp),
            position = WindowPosition(Alignment.Center),
        ),
        decoration = WindowDecoration.Undecorated(),
        transparent = true,
        alwaysOnTop = true,
        resizable = false,
        type = agentApprovalWindowType,
        focusRequestKey = focusRequestKey,
        focusTag = focusTag,
        icon = painterResource(Res.drawable.ic_keyvault),
    ) {
        KeyVaultWindowEssentials(
            processLifecycleProvider = processLifecycleProvider,
            onMinimizeRequest = {},
        ) {
            KeyVaultTheme {
                AgentRequestWindowContent(
                    guard = guard,
                    requestUiState = requestUiState,
                    authReason = authReason,
                    onDeny = onGuardedDeny,
                    requestContent = requestContent,
                )
            }
        }
    }
}

/**
 * Hosts the unlock screen and the request inside the window, and
 * reports every press in the window to the [guard].
 */
@Composable
private fun ApplicationScope.AgentRequestWindowContent(
    guard: AgentApprovalInputGuard,
    requestUiState: Loadable<AgentRequestUiState<AgentPrompt>>,
    authReason: TextHolder,
    onDeny: () -> Unit,
    requestContent: @Composable (request: AgentPrompt, onDecision: (approved: Boolean, reason: String) -> Unit) -> Unit,
) {
    ProvideAgentApprovalInputGuard(
        guard = guard,
        requestId = requestUiState.getOrNull()?.id,
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .agentApprovalInputGuard(guard),
        ) {
            val scr = AuthScreen(
                reason = authReason,
                style = AuthScreen.Style.DIALOG,
                onCancel = onDeny,
                expiresAt = requestUiState.getOrNull()?.expiresAt,
            )
            CompositionLocalProvider(
                LocalAuthScreen provides scr,
                LocalExpressive provides GlobalExpressive.current,
            ) {
                KeyVaultPopupScaffold {
                    AgentUnlockWindow(
                        requestUiState = requestUiState,
                        requestContent = requestContent,
                    )
                }
            }
        }
    }
}

@Composable
internal fun AgentUnlockWindow(
    requestUiState: Loadable<AgentRequestUiState<AgentPrompt>>,
    requestContent: @Composable (request: AgentPrompt, onDecision: (approved: Boolean, reason: String) -> Unit) -> Unit,
) {
    val state = requestUiState.getOrNull()
    if (state == null) {
        ManualAppScreenOnLoading()
        return
    }
    val browser = state.request as? AgentPrompt.Browser
    if (browser?.request?.operation is BrowserOperation.Authorize && !browser.request.requiresIdentity) {
        // This comparison uses only the paired browser's name and the handshake code.
        key(state.id) { requestContent(browser, state.onDecision) }
        return
    }
    ManualAppScreen { vaultState ->
        when (vaultState) {
            is VaultState.Create -> ManualAppScreenOnCreate(vaultState)
            is VaultState.Unlock -> ManualAppScreenOnUnlock(vaultState)
            is VaultState.Loading -> ManualAppScreenOnLoading(vaultState)
            is VaultState.Main -> VaultSessionContent(vaultState.session) {
                key(state.id) { requestContent(state.request, state.onDecision) }
            }
        }
    }
}
