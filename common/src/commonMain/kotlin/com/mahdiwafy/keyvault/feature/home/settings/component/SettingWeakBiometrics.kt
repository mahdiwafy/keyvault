package com.mahdiwafy.keyvault.feature.home.settings.component

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Face
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import com.mahdiwafy.keyvault.common.io.bind
import com.mahdiwafy.keyvault.common.io.effectMap
import com.mahdiwafy.keyvault.common.io.launchIn
import com.mahdiwafy.keyvault.common.model.BiometricAuthException
import com.mahdiwafy.keyvault.common.model.BiometricAuthPrompt
import com.mahdiwafy.keyvault.common.model.BiometricStatus
import com.mahdiwafy.keyvault.common.model.ToastMessage
import com.mahdiwafy.keyvault.common.service.vault.FingerprintReadRepository
import com.mahdiwafy.keyvault.common.usecase.BiometricStatusUseCase
import com.mahdiwafy.keyvault.common.usecase.DisableWeakBiometric
import com.mahdiwafy.keyvault.common.usecase.EnableWeakBiometric
import com.mahdiwafy.keyvault.common.usecase.GetBiometricRequireConfirmation
import com.mahdiwafy.keyvault.common.usecase.ShowMessage
import com.mahdiwafy.keyvault.common.usecase.WindowCoroutineScope
import com.mahdiwafy.keyvault.common.util.flow.EventFlow
import com.mahdiwafy.keyvault.feature.biometric.BiometricPromptEffect
import com.mahdiwafy.keyvault.feature.confirmation.elevatedaccess.ElevatedAccessResult
import com.mahdiwafy.keyvault.feature.confirmation.elevatedaccess.ElevatedAccessRoute
import com.mahdiwafy.keyvault.feature.home.settings.KgSwitch
import com.mahdiwafy.keyvault.feature.home.settings.LocalSettingPaneComponents
import com.mahdiwafy.keyvault.feature.localization.TextHolder
import com.mahdiwafy.keyvault.feature.navigation.LocalNavigationController
import com.mahdiwafy.keyvault.feature.navigation.NavigationIntent
import com.mahdiwafy.keyvault.feature.navigation.registerRouteResultReceiver
import com.mahdiwafy.keyvault.res.*
import com.mahdiwafy.keyvault.res.Res
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import org.jetbrains.compose.resources.stringResource
import org.koin.core.scope.Scope

/**
 * Face unlock (weak / Class 2 biometric) setting. Opt-in, off by
 * default, hidden on devices without an enrolled weak biometric.
 * Turning it on or off requires elevated access (fresh master
 * password / strong biometric), then a weak-biometric prompt enrolls
 * the protector.
 */
fun settingWeakBiometricsProvider(koinScope: Scope): SettingComponent {
    val enableWeakBiometric = koinScope.get<EnableWeakBiometric>()
    val disableWeakBiometric = koinScope.get<DisableWeakBiometric>()
    val showMessage = koinScope.get<ShowMessage>()
    val windowCoroutineScope = koinScope.get<WindowCoroutineScope>()
    return combine(
        koinScope.get<BiometricStatusUseCase>()()
            .map { (it as? BiometricStatus.Available)?.weakCreateCipher != null },
        koinScope.get<FingerprintReadRepository>().get()
            .map { it?.weakBiometric != null },
        koinScope.get<GetBiometricRequireConfirmation>()(),
    ) { weakAvailable, enrolled, requireConfirmation ->
        if (!weakAvailable && !enrolled) {
            null
        } else {
            SettingIi(
                search = SettingIi.Search(
                    group = "biometric",
                    tokens = listOf("face", "face unlock", "weak biometric", "biometric"),
                ),
            ) {
                WeakBiometricsSetting(
                    enrolled = enrolled,
                    weakAvailable = weakAvailable,
                    requireConfirmation = requireConfirmation,
                    enableWeakBiometric = enableWeakBiometric,
                    disableWeakBiometric = disableWeakBiometric,
                    showMessage = showMessage,
                    windowCoroutineScope = windowCoroutineScope,
                )
            }
        }
    }
}

@Composable
private fun WeakBiometricsSetting(
    enrolled: Boolean,
    weakAvailable: Boolean,
    requireConfirmation: Boolean,
    enableWeakBiometric: EnableWeakBiometric,
    disableWeakBiometric: DisableWeakBiometric,
    showMessage: ShowMessage,
    windowCoroutineScope: WindowCoroutineScope,
) {
    val navigation = LocalNavigationController.current
    val promptSink = remember { EventFlow<BiometricAuthPrompt>() }
    rememberCoroutineScope()

    fun runGuarded(block: () -> Unit) {
        val route = registerRouteResultReceiver(
            route = ElevatedAccessRoute(),
        ) { result ->
            if (result is ElevatedAccessResult.Allow) block()
        }
        navigation.queue(NavigationIntent.NavigateToRoute(route))
    }

    LocalSettingPaneComponents.current.KgSwitch(
        icon = Icons.Outlined.Face,
        title = stringResource(Res.string.weak_biometric_unlock_title),
        text = stringResource(
            if (weakAvailable) {
                Res.string.weak_biometric_unlock_description
            } else {
                Res.string.weak_biometric_unlock_unavailable
            },
        ),
        checked = enrolled,
        onCheckedChange = { shouldBeChecked ->
            if (shouldBeChecked) {
                runGuarded {
                    enableWeakBiometric()
                        .effectMap { biometric ->
                            val cipher = biometric.getCipher()
                            promptSink.emit(
                                BiometricAuthPrompt(
                                    title = TextHolder.Res(
                                        Res.string.weak_biometric_unlock_title,
                                    ),
                                    cipher = cipher,
                                    requireConfirmation = requireConfirmation,
                                    weak = true,
                                    onComplete = { result ->
                                        result.fold(
                                            ifLeft = { exception ->
                                                when (exception.code) {
                                                    BiometricAuthException.ERROR_CANCELED,
                                                    BiometricAuthException.ERROR_USER_CANCELED,
                                                    BiometricAuthException.ERROR_NEGATIVE_BUTTON,
                                                        -> return@fold
                                                }
                                                showMessage.copy(
                                                    ToastMessage(
                                                        type = ToastMessage.Type.ERROR,
                                                        title = exception.message
                                                            ?: exception.toString(),
                                                    ),
                                                )
                                            },
                                            ifRight = {
                                                biometric.getCreateIo()
                                                    .launchIn(windowCoroutineScope)
                                            },
                                        )
                                    },
                                ),
                            )
                        }
                        .launchIn(windowCoroutineScope)
                }
            } else {
                runGuarded {
                    disableWeakBiometric().launchIn(windowCoroutineScope)
                }
            }
        },
    )
    BiometricPromptEffect(promptSink)
}
