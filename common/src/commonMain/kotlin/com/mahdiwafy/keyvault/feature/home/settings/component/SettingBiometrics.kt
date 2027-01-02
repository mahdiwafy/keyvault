package com.mahdiwafy.keyvault.feature.home.settings.component

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Fingerprint
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import com.mahdiwafy.keyvault.common.io.bind
import com.mahdiwafy.keyvault.common.io.effectMap
import com.mahdiwafy.keyvault.common.io.ioEffect
import com.mahdiwafy.keyvault.common.io.launchIn
import com.mahdiwafy.keyvault.common.model.BiometricAuthException
import com.mahdiwafy.keyvault.common.model.BiometricAuthPrompt
import com.mahdiwafy.keyvault.common.model.BiometricStatus
import com.mahdiwafy.keyvault.common.model.ToastMessage
import com.mahdiwafy.keyvault.common.service.vault.FingerprintReadRepository
import com.mahdiwafy.keyvault.common.usecase.BiometricStatusUseCase
import com.mahdiwafy.keyvault.common.usecase.DisableBiometric
import com.mahdiwafy.keyvault.common.usecase.EnableBiometric
import com.mahdiwafy.keyvault.common.usecase.GetBiometricRequireConfirmation
import com.mahdiwafy.keyvault.common.usecase.ShowMessage
import com.mahdiwafy.keyvault.common.usecase.WindowCoroutineScope
import com.mahdiwafy.keyvault.common.util.flow.EventFlow
import com.mahdiwafy.keyvault.feature.biometric.BiometricPromptEffect
import com.mahdiwafy.keyvault.feature.confirmation.ConfirmationResult
import com.mahdiwafy.keyvault.feature.confirmation.ConfirmationRoute
import com.mahdiwafy.keyvault.feature.confirmation.ConfirmationRouteFactory
import com.mahdiwafy.keyvault.feature.confirmation.registerRouteResultReceiver
import com.mahdiwafy.keyvault.feature.home.settings.KgSwitch
import com.mahdiwafy.keyvault.feature.home.settings.LocalSettingPaneComponents
import com.mahdiwafy.keyvault.feature.localization.TextHolder
import com.mahdiwafy.keyvault.feature.navigation.LocalNavigationController
import com.mahdiwafy.keyvault.feature.navigation.NavigationIntent
import com.mahdiwafy.keyvault.platform.CurrentPlatform
import com.mahdiwafy.keyvault.platform.Platform
import com.mahdiwafy.keyvault.provider.nativeaccount.keys.NativeApprovalStoreManager
import com.mahdiwafy.keyvault.res.*
import com.mahdiwafy.keyvault.res.Res
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.currentKoinScope
import org.koin.core.scope.Scope

fun settingBiometricsProvider(
    koinScope: Scope,
) = settingBiometricsProvider(
    fingerprintReadRepository = koinScope.get(),
    biometricStatusUseCase = koinScope.get(),
    getBiometricRequireConfirmation = koinScope.get(),
    enableBiometric = koinScope.get(),
    disableBiometric = koinScope.get(),
    showMessage = koinScope.get(),
    windowCoroutineScope = koinScope.get(),
)

fun settingBiometricsProvider(
    fingerprintReadRepository: FingerprintReadRepository,
    biometricStatusUseCase: BiometricStatusUseCase,
    getBiometricRequireConfirmation: GetBiometricRequireConfirmation,
    enableBiometric: EnableBiometric,
    disableBiometric: DisableBiometric,
    showMessage: ShowMessage,
    windowCoroutineScope: WindowCoroutineScope,
): SettingComponent = biometricStatusUseCase()
    .map { (it as? BiometricStatus.Available)?.strongAvailable == true }
    .distinctUntilChanged()
    .flatMapLatest { hasBiometrics ->
        if (hasBiometrics) {
            createSettingComponentFlow(
                fingerprintReadRepository = fingerprintReadRepository,
                getBiometricRequireConfirmation = getBiometricRequireConfirmation,
                enableBiometric = enableBiometric,
                disableBiometric = disableBiometric,
                showMessage = showMessage,
                windowCoroutineScope = windowCoroutineScope,
            )
        } else {
            // hide option if the device does not have biometrics
            flowOf(null)
        }
    }

private fun createSettingComponentFlow(
    fingerprintReadRepository: FingerprintReadRepository,
    getBiometricRequireConfirmation: GetBiometricRequireConfirmation,
    enableBiometric: EnableBiometric,
    disableBiometric: DisableBiometric,
    showMessage: ShowMessage,
    windowCoroutineScope: WindowCoroutineScope,
) = combine(
    getBiometricRequireConfirmation(),
    fingerprintReadRepository.get()
        .map { tokens ->
            tokens?.biometric != null
        },
) { requireConfirmation, biometrics ->
    SettingIi(
        search = SettingIi.Search(
            group = "biometric",
            tokens = buildList {
                add("biometric")
                when (CurrentPlatform) {
                    is Platform.Desktop.Windows -> {
                        add("windows")
                        add("hello")
                    }

                    is Platform.Desktop.Linux -> {
                        add("linux")
                        add("polkit")
                        add("system")
                    }

                    else -> {
                        // Do nothing
                    }
                }
            },
        ),
    ) {
        val promptSink = remember {
            EventFlow<BiometricAuthPrompt>()
        }

        val turnOff = rememberDisableBiometrics(disableBiometric, windowCoroutineScope)
        SettingBiometrics(
            checked = biometrics,
            onCheckedChange = { shouldBeChecked ->
                if (shouldBeChecked) {
                    enableBiometrics(
                        requireConfirmation = requireConfirmation,
                        enableBiometric = enableBiometric,
                        showMessage = showMessage,
                        windowCoroutineScope = windowCoroutineScope,
                        promptSink = promptSink,
                    )
                } else {
                    turnOff()
                }
            },
        )

        BiometricPromptEffect(promptSink)
    }
}

@Composable
private fun rememberDisableBiometrics(
    disableBiometric: DisableBiometric,
    windowCoroutineScope: WindowCoroutineScope,
): () -> Unit {
    val scope = rememberCoroutineScope()
    val koin = currentKoinScope()
    val navigation = LocalNavigationController.current
    val title = stringResource(Res.string.pref_item_biometric_unlock_title)
    val message = stringResource(Res.string.native_approve_independent)
    val label = stringResource(Res.string.native_approve_disable_all)
    return {
        scope.launch {
            val manager = koin.getOrNull<NativeApprovalStoreManager>()
            if (manager == null || manager.statuses().first().none { it.enabled }) {
                disableBiometric().launchIn(windowCoroutineScope)
                return@launch
            }
            val item = ConfirmationRoute.Args.Item.BooleanItem("approvals", title = label)
            val route = koin.get<ConfirmationRouteFactory>().registerRouteResultReceiver(
                args = ConfirmationRoute.Args(title = title, message = message, items = listOf(item)),
            ) { result ->
                if (result is ConfirmationResult.Confirm) {
                    ioEffect {
                        if (result.data[item.key] == true) manager.disable()
                        disableBiometric().bind()
                    }.launchIn(windowCoroutineScope)
                }
            }
            navigation.queue(NavigationIntent.NavigateToRoute(route))
        }
    }
}

private fun enableBiometrics(
    requireConfirmation: Boolean,
    enableBiometric: EnableBiometric,
    showMessage: ShowMessage,
    windowCoroutineScope: WindowCoroutineScope,
    promptSink: EventFlow<BiometricAuthPrompt>,
) {
    enableBiometric(null) // use global session
        .effectMap { biometric ->
            val cipher = biometric.getCipher()
            val prompt = BiometricAuthPrompt(
                title = TextHolder.Res(Res.string.pref_item_biometric_unlock_confirm_title),
                cipher = cipher,
                requireConfirmation = requireConfirmation,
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
            )
            promptSink.emit(prompt)
        }
        .launchIn(windowCoroutineScope)
}

@Composable
private fun SettingBiometrics(
    checked: Boolean,
    onCheckedChange: ((Boolean) -> Unit)?,
) {
    val title = when (CurrentPlatform) {
        is Platform.Desktop.Windows -> Res.string.pref_item_windows_hello_unlock_title
        is Platform.Desktop.Linux -> Res.string.pref_item_system_auth_unlock_title
        else -> Res.string.pref_item_biometric_unlock_title
    }
    LocalSettingPaneComponents.current.KgSwitch(
        icon = Icons.Outlined.Fingerprint,
        title = stringResource(title),
        checked = checked,
        onCheckedChange = onCheckedChange,
    )
}
