package com.mahdiwafy.keyvault.feature.home.settings.component

import androidx.compose.runtime.Composable
import com.mahdiwafy.keyvault.common.io.launchIn
import com.mahdiwafy.keyvault.common.model.BiometricStatus
import com.mahdiwafy.keyvault.common.service.vault.FingerprintReadRepository
import com.mahdiwafy.keyvault.common.usecase.BiometricStatusUseCase
import com.mahdiwafy.keyvault.common.usecase.GetBiometricRequireConfirmation
import com.mahdiwafy.keyvault.common.usecase.PutBiometricRequireConfirmation
import com.mahdiwafy.keyvault.common.usecase.WindowCoroutineScope
import com.mahdiwafy.keyvault.feature.home.settings.KgSwitch
import com.mahdiwafy.keyvault.feature.home.settings.LocalSettingPaneComponents
import com.mahdiwafy.keyvault.platform.CurrentPlatform
import com.mahdiwafy.keyvault.platform.Platform
import com.mahdiwafy.keyvault.res.*
import com.mahdiwafy.keyvault.res.Res
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import org.jetbrains.compose.resources.stringResource
import org.koin.core.scope.Scope

fun settingBiometricsRequireConfirmationProvider(
    koinScope: Scope,
) = settingBiometricsRequireConfirmationProvider(
    fingerprintReadRepository = koinScope.get(),
    biometricStatusUseCase = koinScope.get(),
    getBiometricRequireConfirmation = koinScope.get(),
    putBiometricRequireConfirmation = koinScope.get(),
    windowCoroutineScope = koinScope.get(),
)

fun settingBiometricsRequireConfirmationProvider(
    fingerprintReadRepository: FingerprintReadRepository,
    biometricStatusUseCase: BiometricStatusUseCase,
    getBiometricRequireConfirmation: GetBiometricRequireConfirmation,
    putBiometricRequireConfirmation: PutBiometricRequireConfirmation,
    windowCoroutineScope: WindowCoroutineScope,
): SettingComponent = biometricStatusUseCase()
    .map { it is BiometricStatus.Available && CurrentPlatform is Platform.Mobile }
    .distinctUntilChanged()
    .flatMapLatest { hasBiometrics ->
        if (hasBiometrics) {
            createSettingComponentFlow(
                fingerprintReadRepository = fingerprintReadRepository,
                getBiometricRequireConfirmation = getBiometricRequireConfirmation,
                putBiometricRequireConfirmation = putBiometricRequireConfirmation,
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
    putBiometricRequireConfirmation: PutBiometricRequireConfirmation,
    windowCoroutineScope: WindowCoroutineScope,
) = combine(
    getBiometricRequireConfirmation(),
    fingerprintReadRepository.get()
        .map { tokens ->
            tokens?.biometric != null
        },
) { requireConfirmation, biometrics ->
    val onCheckedChange = { shouldRequireConfirmation: Boolean ->
        putBiometricRequireConfirmation(shouldRequireConfirmation)
            .launchIn(windowCoroutineScope)
        Unit
    }

    SettingIi(
        search = SettingIi.Search(
            group = "biometric",
            tokens = listOf(
                "biometric",
                "confirmation",
            ),
        ),
    ) {
        SettingBiometricsRequireConfirmation(
            checked = requireConfirmation,
            onCheckedChange = onCheckedChange.takeIf { biometrics },
        )
    }
}

@Composable
private fun SettingBiometricsRequireConfirmation(
    checked: Boolean,
    onCheckedChange: ((Boolean) -> Unit)?,
) {
    LocalSettingPaneComponents.current.KgSwitch(
        title = stringResource(Res.string.pref_item_biometric_unlock_require_confirmation_title),
        text = stringResource(Res.string.pref_item_biometric_unlock_require_confirmation_text),
        checked = checked,
        onCheckedChange = onCheckedChange,
    )
}
