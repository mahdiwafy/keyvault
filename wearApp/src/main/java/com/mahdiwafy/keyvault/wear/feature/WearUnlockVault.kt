package com.mahdiwafy.keyvault.wear.feature

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardActionScope
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.LockOpen
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.wear.compose.foundation.lazy.TransformingLazyColumnItemScope
import androidx.wear.compose.foundation.lazy.TransformingLazyColumnScope
import androidx.wear.compose.material3.Icon
import androidx.wear.compose.material3.ListHeader
import androidx.wear.compose.material3.LocalContentColor
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.SurfaceTransformation
import androidx.wear.compose.material3.Text
import androidx.wear.compose.material3.lazy.TransformationSpec
import androidx.wear.compose.material3.lazy.transformedHeight
import com.mahdiwafy.keyvault.common.model.Loadable
import com.mahdiwafy.keyvault.common.model.VaultState
import com.mahdiwafy.keyvault.common.model.fold
import com.mahdiwafy.keyvault.common.usecase.ClearData
import com.mahdiwafy.keyvault.feature.biometric.BiometricPromptEffect
import com.mahdiwafy.keyvault.feature.changepassword.ChangePasswordState
import com.mahdiwafy.keyvault.feature.keyvault.LocalAuthScreen
import com.mahdiwafy.keyvault.feature.keyvault.setup.SetupState
import com.mahdiwafy.keyvault.feature.keyvault.setup.setupScreenState
import com.mahdiwafy.keyvault.feature.keyvault.unlock.UnlockScreenTheVaultIsLockedTitle
import com.mahdiwafy.keyvault.feature.keyvault.unlock.UnlockState
import com.mahdiwafy.keyvault.feature.keyvault.unlock.unlockScreenState
import com.mahdiwafy.keyvault.feature.localization.TextHolder
import com.mahdiwafy.keyvault.feature.localization.TextHolder.Value
import com.mahdiwafy.keyvault.feature.localization.textResource
import com.mahdiwafy.keyvault.feature.yubikey.YubiKeyPromptEffect
import com.mahdiwafy.keyvault.res.Res
import com.mahdiwafy.keyvault.res.setup_button_create_vault
import com.mahdiwafy.keyvault.res.unlock_button_unlock
import com.mahdiwafy.keyvault.ui.DefaultFab
import com.mahdiwafy.keyvault.ui.ExpandedIfNotEmpty
import com.mahdiwafy.keyvault.ui.FabState
import com.mahdiwafy.keyvault.ui.MediumEmphasisAlpha
import com.mahdiwafy.keyvault.ui.PasswordFlatTextField
import com.mahdiwafy.keyvault.ui.focus.focusRequester2
import com.mahdiwafy.keyvault.ui.theme.combineAlpha
import com.mahdiwafy.keyvault.wear.ui.DefaultEdgeButton
import com.mahdiwafy.keyvault.wear.ui.ProxyMaterial3Styles
import com.mahdiwafy.keyvault.wear.ui.WearScaffoldLoader
import com.mahdiwafy.keyvault.wear.ui.WearScaffoldScreen
import com.mahdiwafy.keyvault.wear.ui.surfaceTransformation
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.koinInject

private const val AppTitle = "KeyVault"

@Composable
fun WearUnlockVaultScreen(
    state: VaultState.Unlock,
) {
    val clearData = koinInject<ClearData>()
    val loadableState = unlockScreenState(
        clearData = clearData,
        unlockVaultByMasterPassword = state.unlockWithMasterPassword,
        unlockVaultByBiometric = state.unlockWithBiometric,
        unlockVaultByYubiKey = state.unlockWithYubiKey,
        lockInfo = state.lockInfo,
    )

    // Consume side effects
    loadableState.fold(
        ifLoading = {},
        ifOk = { state ->
            BiometricPromptEffect(state.sideEffects.showBiometricPromptFlow)
            YubiKeyPromptEffect(state.sideEffects.showYubiKeyPromptFlow)
        },
    )

    WearScaffoldScreen(
        title = AppTitle,
        floatingActionState = rememberUnlockUnlockFabState(loadableState),
        floatingActionButton = {
            DefaultEdgeButton(
                icon = {
                    Icon(
                        imageVector = Icons.Outlined.LockOpen,
                        contentDescription = null,
                    )
                },
            ) {
                Text(
                    text = stringResource(Res.string.unlock_button_unlock),
                )
            }
        },
        overlay = {
            WearScaffoldLoader(
                modifier = Modifier,
                visible = loadableState
                    .fold(
                        ifLoading = { true },
                        ifOk = { state ->
                            state.options.isLoading
                        },
                    ),
            )
        },
    ) { transformationSpec ->
        when (val state = loadableState) {
            is Loadable.Loading -> {
                // Do nothing
            }

            is Loadable.Ok -> {
                WearUnlockVaultContent(
                    state = state.value,
                    transformationSpec = transformationSpec,
                )
            }
        }
    }
}

@Composable
fun rememberUnlockUnlockFabState(
    state: Loadable<UnlockState>,
): State<FabState?> {
    val fabOnClick = state.fold(
        ifLoading = { null },
        ifOk = {
            it.unlockVaultByMasterPassword
        },
    )
    val fabState = FabState(
        onClick = fabOnClick,
        model = null,
    )
    return rememberUpdatedState(newValue = fabState)
}

private fun TransformingLazyColumnScope.WearUnlockVaultContent(
    state: UnlockState,
    transformationSpec: TransformationSpec,
) {
    item("top") {
        val surfaceTransformation = SurfaceTransformation(transformationSpec)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .transformedHeight(this, transformationSpec)
                .surfaceTransformation(surfaceTransformation),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            ProxyMaterial3Styles {
                UnlockScreenTheVaultIsLockedTitle()
            }
            val infoOrNull = LocalAuthScreen.current.reason
                ?: state.options.lockReason
                    ?.let(TextHolder::Value)
            ExpandedIfNotEmpty(
                valueOrNull = infoOrNull,
            ) { info ->
                Text(
                    modifier = Modifier
                        .padding(top = 8.dp),
                    textAlign = TextAlign.Center,
                    text = textResource(info),
                    color = LocalContentColor.current
                        .combineAlpha(MediumEmphasisAlpha),
                    style = MaterialTheme.typography.bodySmall,
                )
            }
            Spacer(
                modifier = Modifier
                    .height(8.dp),
            )
        }
    }
    item("center") {
        val surfaceTransformation = SurfaceTransformation(transformationSpec)
        val focusManager = LocalFocusManager.current
        val keyboardController = LocalSoftwareKeyboardController.current
        val keyboardOnGo: (KeyboardActionScope.() -> Unit)? = run {
            val unlockVaultByMasterPassword = state.unlockVaultByMasterPassword
            if (unlockVaultByMasterPassword != null) {
                // lambda
                {
                    keyboardController?.hide()
                    focusManager.clearFocus(force = true)
                    unlockVaultByMasterPassword.invoke()
                }
            } else {
                null
            }
        }
        PasswordFlatTextField(
            modifier = Modifier
                .fillMaxWidth()
                .transformedHeight(this, transformationSpec)
                .surfaceTransformation(surfaceTransformation),
            fieldModifier = Modifier,
            testTag = "field:password",
            value = state.password,
            keyboardOptions = KeyboardOptions(
                imeAction = ImeAction.Go,
                keyboardType = KeyboardType.NumberPassword,
            ),
            keyboardActions = KeyboardActions(
                onGo = keyboardOnGo,
            ),
        )
    }
}
