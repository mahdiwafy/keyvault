package com.mahdiwafy.keyvault.feature.home.settings.component

import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.mahdiwafy.keyvault.common.io.launchIn
import com.mahdiwafy.keyvault.common.model.BiometricStatus
import com.mahdiwafy.keyvault.common.service.vault.FingerprintReadRepository
import com.mahdiwafy.keyvault.common.usecase.BiometricStatusUseCase
import com.mahdiwafy.keyvault.common.usecase.GetBiometricTimeout
import com.mahdiwafy.keyvault.common.usecase.GetBiometricTimeoutVariants
import com.mahdiwafy.keyvault.common.usecase.PutBiometricTimeout
import com.mahdiwafy.keyvault.common.usecase.WindowCoroutineScope
import com.mahdiwafy.keyvault.feature.home.settings.KgPicker
import com.mahdiwafy.keyvault.feature.home.settings.LocalSettingPaneComponents
import com.mahdiwafy.keyvault.feature.localization.TextHolder
import com.mahdiwafy.keyvault.feature.localization.textResource
import com.mahdiwafy.keyvault.platform.LeContext
import com.mahdiwafy.keyvault.res.*
import com.mahdiwafy.keyvault.res.Res
import com.mahdiwafy.keyvault.ui.FlatItemAction
import com.mahdiwafy.keyvault.ui.MediumEmphasisAlpha
import com.mahdiwafy.keyvault.ui.format
import com.mahdiwafy.keyvault.ui.theme.Dimens
import com.mahdiwafy.keyvault.ui.theme.combineAlpha
import kotlin.time.Duration
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import org.jetbrains.compose.resources.stringResource
import org.koin.core.scope.Scope

fun settingRequireMasterPasswordProvider(
    koinScope: Scope,
) = settingRequireMasterPasswordProvider(
    fingerprintReadRepository = koinScope.get(),
    biometricStatusUseCase = koinScope.get(),
    getBiometricTimeout = koinScope.get(),
    getBiometricTimeoutVariants = koinScope.get(),
    putBiometricTimeout = koinScope.get(),
    windowCoroutineScope = koinScope.get(),
    context = koinScope.get(),
)

fun settingRequireMasterPasswordProvider(
    fingerprintReadRepository: FingerprintReadRepository,
    biometricStatusUseCase: BiometricStatusUseCase,
    getBiometricTimeout: GetBiometricTimeout,
    getBiometricTimeoutVariants: GetBiometricTimeoutVariants,
    putBiometricTimeout: PutBiometricTimeout,
    windowCoroutineScope: WindowCoroutineScope,
    context: LeContext,
): SettingComponent = biometricStatusUseCase()
    .map { it is BiometricStatus.Available }
    .distinctUntilChanged()
    .flatMapLatest { hasBiometrics ->
        if (hasBiometrics) {
            createSettingComponentFlow(
                fingerprintReadRepository = fingerprintReadRepository,
                getBiometricTimeout = getBiometricTimeout,
                getBiometricTimeoutVariants = getBiometricTimeoutVariants,
                putBiometricTimeout = putBiometricTimeout,
                windowCoroutineScope = windowCoroutineScope,
                context = context,
            )
        } else {
            // hide option if the device does not have biometrics
            flowOf(null)
        }
    }

private suspend fun createSettingComponentFlow(
    fingerprintReadRepository: FingerprintReadRepository,
    getBiometricTimeout: GetBiometricTimeout,
    getBiometricTimeoutVariants: GetBiometricTimeoutVariants,
    putBiometricTimeout: PutBiometricTimeout,
    windowCoroutineScope: WindowCoroutineScope,
    context: LeContext,
) = combine(
    getBiometricTimeout(),
    getBiometricTimeoutVariants()
        .combine(
            flow = fingerprintReadRepository.get()
                .map { tokens ->
                    tokens?.biometric != null
                },
        ) { variants, hasBiometricEnabled ->
            variants.takeIf { hasBiometricEnabled }.orEmpty()
        },
) { timeout, variants ->
    val text = getRequirePasswordDurationTitle(timeout, context)
    val dropdown = variants
        .map { duration ->
            val actionSelected = duration == timeout
            val actionTitle = getRequirePasswordDurationTitle(duration, context)
            FlatItemAction(
                id = "settings.requireMasterPassword.${duration.inWholeSeconds}",
                title = TextHolder.Value(actionTitle),
                selected = actionSelected,
                onClick = {
                    putBiometricTimeout(duration)
                        .launchIn(windowCoroutineScope)
                },
            )
        }

    SettingIi(
        search = SettingIi.Search(
            group = "password",
            tokens = listOf(
                "master",
                "password",
            ),
        ),
    ) {
        SettingRequireMasterPassword(
            text = text,
            dropdown = dropdown,
        )
    }
}

private suspend fun getRequirePasswordDurationTitle(duration: Duration, context: LeContext) =
    when (duration) {
        Duration.ZERO -> textResource(
            Res.string.pref_item_require_app_password_immediately_text,
            context,
        )

        Duration.INFINITE -> textResource(
            Res.string.pref_item_require_app_password_never_text,
            context,
        )

        else -> duration.format(context)
    }

@Composable
fun SettingRequireMasterPassword(
    text: String,
    dropdown: List<FlatItemAction>,
) {
    LocalSettingPaneComponents.current.KgPicker(
        title = stringResource(Res.string.pref_item_require_app_password_title),
        text = text,
        footer = {
            SettingRequireMasterPasswordFooter(
                modifier = Modifier
                    .padding(horizontal = Dimens.contentPadding),
            )
        },
        dropdown = dropdown,
    )
}

@Composable
private fun ColumnScope.SettingRequireMasterPasswordFooter(
    modifier: Modifier = Modifier,
) {
    Text(
        modifier = modifier,
        color = LocalContentColor.current
            .combineAlpha(MediumEmphasisAlpha),
        style = MaterialTheme.typography.bodySmall,
        text = stringResource(Res.string.pref_item_require_app_password_note),
    )
}
