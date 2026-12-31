package com.mahdiwafy.keyvault.wear.feature

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.KeyboardActionScope
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.remember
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
import androidx.wear.compose.foundation.lazy.TransformingLazyColumnScope
import androidx.wear.compose.material3.Icon
import androidx.wear.compose.material3.SurfaceTransformation
import androidx.wear.compose.material3.Text
import androidx.wear.compose.material3.lazy.TransformationSpec
import androidx.wear.compose.material3.lazy.transformedHeight
import com.mahdiwafy.keyvault.common.model.Loadable
import com.mahdiwafy.keyvault.common.model.VaultState
import com.mahdiwafy.keyvault.common.model.fold
import com.mahdiwafy.keyvault.common.service.flavor.FlavorConfig
import com.mahdiwafy.keyvault.feature.biometric.BiometricPromptEffect
import com.mahdiwafy.keyvault.feature.keyvault.setup.SetupState
import com.mahdiwafy.keyvault.feature.keyvault.setup.keyvaultSpan
import com.mahdiwafy.keyvault.feature.keyvault.setup.setupScreenState
import com.mahdiwafy.keyvault.feature.keyvault.unlock.unlockScreenTitlePadding
import com.mahdiwafy.keyvault.res.Res
import com.mahdiwafy.keyvault.res.setup_button_create_vault
import com.mahdiwafy.keyvault.res.setup_header_text
import com.mahdiwafy.keyvault.ui.DisabledEmphasisAlpha
import com.mahdiwafy.keyvault.ui.FabState
import com.mahdiwafy.keyvault.ui.PasswordFlatTextField
import com.mahdiwafy.keyvault.ui.theme.combineAlpha
import com.mahdiwafy.keyvault.wear.ui.DefaultEdgeButton
import com.mahdiwafy.keyvault.wear.ui.ProxyMaterial3Styles
import com.mahdiwafy.keyvault.wear.ui.WearScaffoldLoader
import com.mahdiwafy.keyvault.wear.ui.WearScaffoldScreen
import com.mahdiwafy.keyvault.wear.ui.surfaceTransformation
import kotlin.getValue
import org.jetbrains.compose.resources.stringResource

private const val AppTitle = "KeyVault"

@Composable
fun WearCreateVaultScreen(
    state: VaultState.Create,
) {
    val loadableState = setupScreenState(
        createVaultWithMasterPassword = state.createWithMasterPassword,
        createVaultWithMasterPasswordAndBiometric = state.createWithMasterPasswordAndBiometric,
    )

    // Consume side effects
    loadableState.fold(
        ifLoading = {},
        ifOk = { state ->
            BiometricPromptEffect(state.sideEffects.showBiometricPromptFlow)
        },
    )

    WearScaffoldScreen(
        title = AppTitle,
        floatingActionState = rememberCreateVaultFabState(loadableState),
        floatingActionButton = {
            DefaultEdgeButton(
                icon = {
                    Icon(
                        imageVector = Icons.Outlined.Add,
                        contentDescription = null,
                    )
                },
            ) {
                Text(
                    text = stringResource(Res.string.setup_button_create_vault),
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
                            state.isLoading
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
                WearCreateVaultContent(
                    state = state.value,
                    transformationSpec = transformationSpec,
                )
            }
        }
    }
}

@Composable
fun rememberCreateVaultFabState(
    state: Loadable<SetupState>,
): State<FabState?> {
    val fabOnClick = state.fold(
        ifLoading = { null },
        ifOk = {
            it.onCreateVault
        },
    )
    val fabState = FabState(
        onClick = fabOnClick,
        model = null,
    )
    return rememberUpdatedState(newValue = fabState)
}

private fun TransformingLazyColumnScope.WearCreateVaultContent(
    state: SetupState,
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
                WearCreateVaultTitle()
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
        val keyboardOnGo: (KeyboardActionScope.() -> Unit)? = kotlin.run {
            val unlockVaultByMasterPassword = state.onCreateVault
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

@Composable
private fun ColumnScope.WearCreateVaultTitle() {
    Text(
        modifier = Modifier
            .fillMaxWidth(),
        text = stringResource(Res.string.setup_header_text),
        style = androidx.compose.material3.MaterialTheme.typography.bodyMedium,
        textAlign = TextAlign.Center,
    )
}
