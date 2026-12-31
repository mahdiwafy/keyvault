package com.mahdiwafy.keyvault.feature.biometric

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.withResumed
import arrow.core.left
import arrow.core.right
import com.mahdiwafy.keyvault.autotype.biometricsVerify
import com.mahdiwafy.keyvault.common.model.BiometricAuthPrompt
import com.mahdiwafy.keyvault.common.model.BiometricAuthPromptSimple
import com.mahdiwafy.keyvault.common.model.PureBiometricAuthPrompt
import com.mahdiwafy.keyvault.common.service.session.VaultSessionLocker
import com.mahdiwafy.keyvault.feature.localization.textResource
import com.mahdiwafy.keyvault.platform.LocalLeContext
import com.mahdiwafy.keyvault.ui.CollectedEffect
import com.mahdiwafy.keyvault.ui.LocalComposeWindow
import com.mahdiwafy.keyvault.ui.LocalWindowSystemPrompts
import com.mahdiwafy.keyvault.ui.track
import com.mahdiwafy.keyvault.ui.nativeWindowHandle
import kotlinx.coroutines.flow.Flow
import org.koin.compose.koinInject

@Composable
actual fun BiometricPromptEffect(flow: Flow<PureBiometricAuthPrompt>) {
    val context by rememberUpdatedState(LocalLeContext)
    val lifecycle by rememberUpdatedState(LocalLifecycleOwner.current)
    val promptHost = koinInject<BiometricPromptHost>()
    val window = LocalComposeWindow.current
    val windowHandle = remember(window) { window.nativeWindowHandle ?: 0L }
    val systemPrompts = LocalWindowSystemPrompts.current
    val sessionLocker = koinInject<VaultSessionLocker>()
    CollectedEffect(flow) { event ->
        // We want the screen to be visible and on front, when the biometric
        // prompt is popping up. Only wait once: the prompt takes the focus
        // and pauses the window, the result must not wait for a resume.
        lifecycle.lifecycle.withResumed {}
        when (event) {
            is BiometricAuthPrompt -> {
                val title = textResource(event.title, context)
                kotlin.runCatching {
                    systemPrompts.track(sessionLocker) {
                        promptHost.materialize(
                            request = BiometricPromptRequest(title, windowHandle),
                            cipher = event.cipher,
                        )
                    }
                }.fold(
                    onSuccess = {
                        runCatching {
                            event.onComplete(event.cipher.right())
                        }
                            .onFailure { event.cipher.clear() }
                            .getOrThrow()
                    },
                    onFailure = {
                        event.cipher.clear()
                        val result = it.toBiometricAuthException(context)
                            .left()
                        event.onComplete(result)
                    },
                )
            }

            is BiometricAuthPromptSimple -> {
                val title = textResource(event.title, context)
                kotlin.runCatching {
                    systemPrompts.track(sessionLocker) {
                        biometricsVerify(
                            windowHandle = windowHandle,
                            title = title,
                        )
                    }
                }.fold(
                    onSuccess = {
                        val result = Unit.right()
                        event.onComplete(result)
                    },
                    onFailure = {
                        val result = it.toBiometricAuthException(context)
                            .left()
                        event.onComplete(result)
                    },
                )
            }
        }
    }
}
