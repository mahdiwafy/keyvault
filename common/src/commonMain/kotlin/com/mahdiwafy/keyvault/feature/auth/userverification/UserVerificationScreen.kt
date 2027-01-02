package com.mahdiwafy.keyvault.feature.auth.userverification

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardActionScope
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Face
import androidx.compose.material.icons.outlined.Fingerprint
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.mahdiwafy.keyvault.common.model.getOrNull
import com.mahdiwafy.keyvault.feature.biometric.BiometricPromptEffect
import com.mahdiwafy.keyvault.feature.keyvault.unlock.UnlockScreenContainer
import com.mahdiwafy.keyvault.feature.navigation.Route
import com.mahdiwafy.keyvault.feature.yubikey.YubiKeyPromptEffect
import com.mahdiwafy.keyvault.res.Res
import com.mahdiwafy.keyvault.res.*
import com.mahdiwafy.keyvault.ui.ExpandedIfNotEmpty
import com.mahdiwafy.keyvault.ui.OtherScaffold
import com.mahdiwafy.keyvault.ui.PasswordFlatTextField
import com.mahdiwafy.keyvault.ui.focus.FocusRequester2
import com.mahdiwafy.keyvault.ui.focus.focusRequester2
import com.mahdiwafy.keyvault.ui.icons.KeyVaultYubiKey
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.stringResource

/**
 * Long enough for the field to be attached before it is asked for focus; only ever
 * used when there is no hardware method, so the keyboard does not fight a prompt.
 */
private const val AUTO_FOCUS_DELAY_MS = 80L

/**
 * The in-place "prove you are present" gate.
 *
 * Mounted as a node by whoever owns the surface, so it renders as the whole screen
 * with no cancel of its own — the host's own chrome supplies the way out.
 */
class UserVerificationRoute(
    private val onAuthenticated: () -> Unit,
) : Route {
    @Composable
    override fun Content(
    ) {
        UserVerificationScreen(
            onAuthenticated = onAuthenticated,
        )
    }
}

@Composable
fun UserVerificationScreen(
    onAuthenticated: () -> Unit,
) {
    val state = produceUserVerificationState(
        onAuthenticated = onAuthenticated,
    )
    val content = state.content.getOrNull()
        ?: return

    BiometricPromptEffect(content.sideEffects.showBiometricPromptFlow)
    YubiKeyPromptEffect(content.sideEffects.showYubiKeyPromptFlow)
    OtherScaffold {
        UnlockScreenContainer(
            top = {
                UserVerificationHeader()
            },
            center = {
                UserVerificationPasswordField(
                    content = content,
                )
            },
            bottom = {
                UserVerificationActions(
                    content = content,
                )
            },
        )
    }
}

@Composable
private fun UserVerificationHeader() {
    Text(
        textAlign = TextAlign.Center,
        text = stringResource(Res.string.userverification_header_text),
        style = MaterialTheme.typography.bodyLarge,
    )
}

@Composable
private fun UserVerificationPasswordField(
    content: UserVerificationState.Content,
) {
    val requester = remember {
        FocusRequester2()
    }
    val keyboardOnGo: (KeyboardActionScope.() -> Unit)? =
        if (content.onVerify != null) {
            // lambda
            {
                content.onVerify.invoke()
            }
        } else {
            null
        }
    val pin = content.pin
    if (pin != null && pin.isPinMode) {
        val pinOnGo: (KeyboardActionScope.() -> Unit)? =
            pin.onVerify?.let { verify -> { verify.invoke() } }
        PasswordFlatTextField(
            modifier = Modifier
                .focusRequester2(requester),
            testTag = "field:pin",
            label = stringResource(Res.string.pin_unlock_label),
            value = pin.field,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.NumberPassword,
                imeAction = ImeAction.Go,
            ),
            keyboardActions = KeyboardActions(
                onGo = pinOnGo,
            ),
        )
    } else {
        PasswordFlatTextField(
            modifier = Modifier
                .focusRequester2(requester),
            testTag = "field:password",
            value = content.password,
            keyboardOptions = KeyboardOptions(
                imeAction = ImeAction.Go,
            ),
            keyboardActions = KeyboardActions(
                onGo = keyboardOnGo,
            ),
        )
    }
    if (pin != null) {
        TextButton(
            modifier = Modifier
                .testTag("btn:togglePinMode"),
            onClick = {
                if (pin.isPinMode) {
                    pin.onUseMasterPassword?.invoke()
                } else {
                    pin.onUsePin?.invoke()
                }
            },
        ) {
            Text(
                text = stringResource(
                    if (pin.isPinMode) {
                        Res.string.pin_unlock_use_master_password
                    } else {
                        Res.string.pin_unlock_use_pin
                    },
                ),
            )
        }
    }
    LaunchedEffect(requester) {
        delay(AUTO_FOCUS_DELAY_MS)
        if (content.biometric == null && content.yubiKey == null) {
            requester.requestFocus()
        }
    }
}

@Composable
private fun ColumnScope.UserVerificationActions(
    content: UserVerificationState.Content,
) {
    val activeVerify = content.pin
        ?.takeIf { it.isPinMode }
        ?.onVerify
        ?: content.onVerify
    val onVerifyClick by rememberUpdatedState(
        activeVerify,
    )
    Button(
        modifier = Modifier
            .testTag("btn:go")
            .fillMaxWidth(),
        enabled = activeVerify != null,
        onClick = {
            onVerifyClick?.invoke()
        },
    ) {
        Text(
            text = stringResource(Res.string.userverification_button_go),
        )
    }
    UserVerificationHardwareButtons(
        content = content,
    )
}

@Composable
private fun ColumnScope.UserVerificationHardwareButtons(
    content: UserVerificationState.Content,
) {
    ExpandedIfNotEmpty(
        modifier = Modifier
            .align(Alignment.CenterHorizontally),
        valueOrNull = Unit.takeIf {
            content.biometric != null || content.yubiKey != null
        },
    ) {
        Row(
            modifier = Modifier
                .padding(top = 32.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            if (content.biometric != null) {
                UserVerificationHardwareButton(
                    onClick = content.biometric.onClick,
                    imageVector = if (content.biometric.weak) {
                        Icons.Outlined.Face
                    } else {
                        Icons.Outlined.Fingerprint
                    },
                )
            }
            if (content.yubiKey != null) {
                UserVerificationHardwareButton(
                    onClick = content.yubiKey.onClick,
                    imageVector = Icons.Outlined.KeyVaultYubiKey,
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun UserVerificationHardwareButton(
    onClick: (() -> Unit)?,
    imageVector: ImageVector,
) {
    val updatedOnClick by rememberUpdatedState(onClick)
    Button(
        enabled = onClick != null,
        shapes = ButtonDefaults.shapes(),
        colors = ButtonDefaults.outlinedButtonColors(),
        elevation = null,
        border = ButtonDefaults.outlinedButtonBorder(
            enabled = onClick != null,
        ),
        onClick = {
            updatedOnClick?.invoke()
        },
        contentPadding = PaddingValues(16.dp),
    ) {
        Icon(
            imageVector = imageVector,
            contentDescription = null,
        )
    }
}
