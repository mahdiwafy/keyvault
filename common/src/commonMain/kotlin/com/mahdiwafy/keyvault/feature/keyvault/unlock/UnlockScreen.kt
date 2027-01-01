package com.mahdiwafy.keyvault.feature.keyvault.unlock

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.KeyboardActionScope
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Fingerprint
import androidx.compose.material.icons.outlined.LockOpen
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.LocalTextStyle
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
import androidx.compose.ui.autofill.ContentType
import androidx.compose.ui.autofill.contentType
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.mahdiwafy.keyvault.common.model.VaultState
import com.mahdiwafy.keyvault.common.model.fold
import com.mahdiwafy.keyvault.feature.biometric.BiometricPromptEffect
import com.mahdiwafy.keyvault.feature.dialog.DialogContent
import com.mahdiwafy.keyvault.feature.keyvault.AuthScreen
import com.mahdiwafy.keyvault.feature.keyvault.LocalAuthScreen
import com.mahdiwafy.keyvault.feature.localization.TextHolder
import com.mahdiwafy.keyvault.feature.localization.textResource
import com.mahdiwafy.keyvault.feature.yubikey.YubiKeyPromptEffect
import com.mahdiwafy.keyvault.platform.CurrentPlatform
import com.mahdiwafy.keyvault.platform.LocalWindowRev
import com.mahdiwafy.keyvault.platform.Platform
import com.mahdiwafy.keyvault.res.*
import com.mahdiwafy.keyvault.res.Res
import com.mahdiwafy.keyvault.ui.ExpandedIfNotEmpty
import com.mahdiwafy.keyvault.ui.KeyVaultLoadingIndicator
import com.mahdiwafy.keyvault.ui.MediumEmphasisAlpha
import com.mahdiwafy.keyvault.ui.OptionsButton
import com.mahdiwafy.keyvault.ui.OtherScaffold
import com.mahdiwafy.keyvault.ui.PasswordFlatTextField
import com.mahdiwafy.keyvault.ui.focus.FocusRequester2
import com.mahdiwafy.keyvault.ui.focus.focusRequester2
import com.mahdiwafy.keyvault.ui.icons.KeyVaultYubiKey
import com.mahdiwafy.keyvault.ui.rememberCountdownText
import com.mahdiwafy.keyvault.ui.skeleton.SkeletonButton
import com.mahdiwafy.keyvault.ui.skeleton.SkeletonTextField
import com.mahdiwafy.keyvault.ui.theme.Dimens
import com.mahdiwafy.keyvault.ui.theme.combineAlpha
import kotlin.time.Duration.Companion.milliseconds
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.currentKoinScope

val unlockScreenTitlePadding = 24.dp
val unlockScreenActionPadding = 8.dp

@Composable
fun UnlockScreen(
    /**
     * Unlocks a vault with the key derived from a
     * given password.
     */
    unlockVaultByMasterPassword: VaultState.Unlock.WithPassword,
    unlockVaultByBiometric: VaultState.Unlock.WithBiometric?,
    unlockVaultByYubiKey: VaultState.Unlock.WithYubiKey?,
    lockInfo: VaultState.Unlock.LockInfo?,
    unlockVaultByFido2: VaultState.Unlock.WithFido2? = null,
    autoPrompt: VaultState.Unlock.AutoPrompt = VaultState.Unlock.AutoPrompt.Biometric,
    unlockVaultByPin: VaultState.Unlock.WithPin? = null,
) {
    val loadableState = unlockScreenState(
        clearData = currentKoinScope().get(),
        unlockVaultByMasterPassword = unlockVaultByMasterPassword,
        unlockVaultByBiometric = unlockVaultByBiometric,
        unlockVaultByYubiKey = unlockVaultByYubiKey,
        lockInfo = lockInfo,
        unlockVaultByFido2 = unlockVaultByFido2,
        autoPrompt = autoPrompt,
        unlockVaultByPin = unlockVaultByPin,
    )
    when (LocalAuthScreen.current.style) {
        AuthScreen.Style.FULL_SCREEN -> {
            loadableState.fold(
                ifLoading = {
                    UnlockScreenSkeleton()
                },
                ifOk = { state ->
                    UnlockScreen(state)
                },
            )
        }

        AuthScreen.Style.DIALOG -> {
            loadableState.fold(
                ifLoading = {
                    UnlockDialogSkeleton()
                },
                ifOk = { state ->
                    UnlockDialog(state)
                },
            )
        }
    }
}

@Composable
private fun UnlockDialogSkeleton() {
    DialogContent(
        icon = {
            Box(
                modifier = Modifier
                    .size(56.dp),
            ) {
                Image(
                    modifier = Modifier
                        .fillMaxSize(),
                    painter = painterResource(Res.drawable.ic_keyvault),
                    contentDescription = null,
                )
            }
        },
        title = null,
        content = {
            Column {
                SkeletonTextField(
                    modifier = Modifier
                        .padding(horizontal = Dimens.fieldHorizontalPadding)
                        .fillMaxWidth(),
                )
            }
        },
        fill = true,
        actions = {
            SkeletonButton(
                modifier = Modifier
                    .weight(1f),
            )
        },
    )
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun UnlockDialog(
    unlockState: UnlockState,
) {
    val focusRequester = rememberFocusRequesterAndAutoRequest(unlockState)

    BiometricPromptEffect(unlockState.sideEffects.showBiometricPromptFlow)
    YubiKeyPromptEffect(unlockState.sideEffects.showYubiKeyPromptFlow)
    com.mahdiwafy.keyvault.feature.fido2.Fido2PromptEffect(unlockState.sideEffects.showFido2PromptFlow)

    val infoOrNull = LocalAuthScreen.current.reason
        ?: unlockState.options.lockReason
            ?.let(TextHolder::Value)
    DialogContent(
        icon = {
            Box(
                modifier = Modifier
                    .aspectRatio(1f, matchHeightConstraintsFirst = true)
                    .fillMaxSize(),
            ) {
                Image(
                    modifier = Modifier
                        .fillMaxSize(),
                    painter = painterResource(Res.drawable.ic_keyvault),
                    contentDescription = null,
                )
            }
        },
        title = if (infoOrNull != null) {
            // composable
            {
                Text(
                    text = textResource(infoOrNull),
                )
            }
        } else {
            null
        },
        content = {
            Column {
                Text(
                    modifier = Modifier
                        .padding(horizontal = Dimens.textHorizontalPadding),
                    text = stringResource(Res.string.unlock_header_text),
                    style = MaterialTheme.typography.bodyMedium,
                )

                Spacer(
                    modifier = Modifier
                        .height(16.dp),
                )

                UnlockCredentialField(
                    modifier = Modifier
                        .padding(horizontal = Dimens.fieldHorizontalPadding)
                        .fillMaxWidth(),
                    unlockState = unlockState,
                    focusRequester = focusRequester,
                )

                ExpandedHardwareUnlockIfExists(
                    unlockState = unlockState,
                )
            }
        },
        fill = true,
        actions = {
            Row(
                modifier = Modifier
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                val updatedOnCancel by rememberUpdatedState(LocalAuthScreen.current.onCancel)
                if (updatedOnCancel != null) {
                    TextButton(
                        modifier = Modifier
                            .weight(1f, fill = true),
                        onClick = {
                            updatedOnCancel?.invoke()
                        },
                        shapes = ButtonDefaults.shapes(),
                    ) {
                        Text(
                            text = stringResource(Res.string.cancel),
                            maxLines = 1,
                        )
                    }
                }
                UnlockCtaButton(
                    modifier = Modifier
                        .weight(1f, fill = true),
                    unlockState = unlockState,
                    showIcon = updatedOnCancel == null, // save space
                )
            }
        },
    )
}

@Composable
private fun UnlockScreenSkeleton() {
    OtherScaffold {
        UnlockScreenContainer(
            top = {
                UnlockScreenTheVaultIsLockedTitle()
            },
            center = {
                SkeletonTextField(
                    modifier = Modifier
                        .fillMaxWidth(),
                )
            },
            bottom = {
                SkeletonButton(
                    modifier = Modifier
                        .fillMaxWidth(),
                )
            },
        )
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun UnlockScreen(
    unlockState: UnlockState,
) {
    val focusRequester = rememberFocusRequesterAndAutoRequest(unlockState)

    BiometricPromptEffect(unlockState.sideEffects.showBiometricPromptFlow)
    YubiKeyPromptEffect(unlockState.sideEffects.showYubiKeyPromptFlow)
    com.mahdiwafy.keyvault.feature.fido2.Fido2PromptEffect(unlockState.sideEffects.showFido2PromptFlow)
    OtherScaffold(
        actions = {
            OptionsButton(actions = unlockState.options.actions)
        },
    ) {
        UnlockScreenContainer(
            top = {
                UnlockScreenTheVaultIsLockedTitle()
                val infoOrNull = LocalAuthScreen.current.reason
                    ?: unlockState.options.lockReason
                        ?.let(TextHolder::Value)
                ExpandedIfNotEmpty(
                    valueOrNull = infoOrNull,
                ) { info ->
                    Text(
                        modifier = Modifier
                            .padding(top = 16.dp),
                        textAlign = TextAlign.Center,
                        text = textResource(info),
                        color = LocalContentColor.current
                            .combineAlpha(MediumEmphasisAlpha),
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
            },
            center = {
                UnlockCredentialField(
                    modifier = Modifier,
                    unlockState = unlockState,
                    focusRequester = focusRequester,
                )
            },
            bottom = {
                UnlockCtaButton(
                    modifier = Modifier
                        .fillMaxWidth(),
                    unlockState = unlockState,
                )
                ExpandedHardwareUnlockIfExists(
                    unlockState = unlockState,
                )
            },
        )
    }
}

@Composable
private fun rememberFocusRequesterAndAutoRequest(
    unlockState: UnlockState,
): FocusRequester2 {
    val windowRev = LocalWindowRev.current
    val focusRequester = remember {
        FocusRequester2()
    }

    val updatedHasHardwareUnlock by rememberUpdatedState(
        unlockState.options.hasAlternativeUnlock,
    )
    LaunchedEffect(focusRequester, windowRev) {
        val delayMs = if (CurrentPlatform is Platform.Mobile) {
            200L
        } else {
            100L
        }
        delay(delayMs.milliseconds)
        // If we focus a password field and request the biometrics,
        // then the keyboard pops-up after we have successfully used
        // the biometrics to unlock. Looks super junky.
        if (!updatedHasHardwareUnlock) {
            focusRequester.requestFocus()
        }
    }

    return focusRequester
}

/**
 * The PIN field when PIN unlock is set and PIN mode is active, the
 * master password field otherwise. The toggle keeps the master
 * password fallback always reachable.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun UnlockCredentialField(
    modifier: Modifier = Modifier,
    unlockState: UnlockState,
    focusRequester: FocusRequester2,
) {
    val pinForm = unlockState.pin
    Column(modifier = modifier) {
        if (pinForm != null && pinForm.isPinMode) {
            val keyboardOnGo: (KeyboardActionScope.() -> Unit)? =
                pinForm.unlockVaultByPin?.let { unlock -> { unlock.invoke() } }
            PasswordFlatTextField(
                modifier = Modifier.fillMaxWidth(),
                fieldModifier = Modifier
                    .focusRequester2(focusRequester),
                testTag = "field:pin",
                label = stringResource(Res.string.pin_unlock_label),
                value = pinForm.field,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.NumberPassword,
                    imeAction = ImeAction.Go,
                ),
                keyboardActions = KeyboardActions(
                    onGo = keyboardOnGo,
                ),
            )
        } else {
            UnlockPasswordField(
                modifier = Modifier.fillMaxWidth(),
                unlockState = unlockState,
                focusRequester = focusRequester,
            )
        }
        if (pinForm != null) {
            TextButton(
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .testTag("btn:togglePinMode"),
                onClick = {
                    if (pinForm.isPinMode) {
                        pinForm.onUseMasterPassword?.invoke()
                    } else {
                        pinForm.onUsePin?.invoke()
                    }
                },
            ) {
                Text(
                    text = stringResource(
                        if (pinForm.isPinMode) {
                            Res.string.pin_unlock_use_master_password
                        } else {
                            Res.string.pin_unlock_use_pin
                        },
                    ),
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun UnlockPasswordField(
    modifier: Modifier = Modifier,
    unlockState: UnlockState,
    focusRequester: FocusRequester2,
) {
    val keyboardOnGo: (KeyboardActionScope.() -> Unit)? =
        if (unlockState.unlockVaultByMasterPassword != null) {
            // lambda
            {
                unlockState.unlockVaultByMasterPassword.invoke()
            }
        } else {
            null
        }
    PasswordFlatTextField(
        modifier = modifier,
        fieldModifier = Modifier
            .focusRequester2(focusRequester)
            .contentType(ContentType.Password),
        testTag = "field:password",
        value = unlockState.password,
        keyboardOptions = KeyboardOptions(
            imeAction = ImeAction.Go,
        ),
        keyboardActions = KeyboardActions(
            onGo = keyboardOnGo,
        ),
    )
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun UnlockCtaButton(
    modifier: Modifier = Modifier,
    unlockState: UnlockState,
    showIcon: Boolean = true,
) {
    val pinForm = unlockState.pin?.takeIf { it.isPinMode }
    val onUnlockButtonClick by rememberUpdatedState(
        pinForm?.unlockVaultByPin ?: unlockState.unlockVaultByMasterPassword,
    )
    Button(
        modifier = modifier
            .testTag("btn:go"),
        shapes = ButtonDefaults.shapes(),
        enabled = onUnlockButtonClick != null,
        contentPadding = ButtonDefaults.contentPaddingFor(
            buttonHeight = ButtonDefaults.MinHeight,
        ),
        onClick = {
            onUnlockButtonClick?.invoke()
        },
    ) {
        if (showIcon) {
            Crossfade(
                modifier = Modifier
                    .size(ButtonDefaults.IconSize),
                targetState = unlockState.options.isLoading,
            ) { isLoading ->
                if (isLoading) {
                    KeyVaultLoadingIndicator()
                } else {
                    Icon(
                        imageVector = Icons.Outlined.LockOpen,
                        contentDescription = null,
                    )
                }
            }
            Spacer(
                modifier = Modifier
                    .width(ButtonDefaults.IconSpacing),
            )
        }

        val textStyle = LocalTextStyle.current
        Text(
            modifier = Modifier
                .weight(1f, fill = false),
            text = stringResource(Res.string.unlock_button_unlock),
            maxLines = 1,
            style = textStyle,
        )

        val countdown = rememberCountdownText(LocalAuthScreen.current.expiresAt)
        if (countdown != null) {
            Spacer(
                modifier = Modifier
                    .width(8.dp),
            )
            Text(
                text = "($countdown)",
                color = LocalContentColor.current
                    .combineAlpha(MediumEmphasisAlpha),
                maxLines = 1,
                style = textStyle,
            )
        }
    }
}

/**
 * Expands as a row of additional unlock methods, if those are
 * currently set up and available.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun ExpandedHardwareUnlockIfExists(
    unlockState: UnlockState,
) {
    ExpandedIfNotEmpty(
        valueOrNull = Unit.takeIf {
            unlockState.options.hasAlternativeUnlock
        },
    ) {
        val onBiometricButtonClick by rememberUpdatedState(unlockState.options.biometric?.onClick)
        val onYubiKeyButtonClick by rememberUpdatedState(unlockState.options.yubiKey?.onClick)
        val onFido2ButtonClick by rememberUpdatedState(unlockState.options.fido2?.onClick)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 32.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterHorizontally),
        ) {
            if (unlockState.options.biometric != null) {
                Button(
                    enabled = unlockState.options.biometric.onClick != null,
                    shapes = ButtonDefaults.shapes(),
                    colors = ButtonDefaults.outlinedButtonColors(),
                    elevation = null,
                    border = ButtonDefaults.outlinedButtonBorder(),
                    onClick = {
                        onBiometricButtonClick?.invoke()
                    },
                    contentPadding = PaddingValues(16.dp),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Fingerprint,
                        contentDescription = null,
                    )
                }
            }
            if (unlockState.options.fido2 != null) {
                Fido2UnlockButton(
                    enabled = unlockState.options.fido2.onClick != null,
                    onClick = { onFido2ButtonClick?.invoke() },
                )
            }
            if (unlockState.options.yubiKey != null) {
                Button(
                    enabled = unlockState.options.yubiKey.onClick != null,
                    shapes = ButtonDefaults.shapes(),
                    colors = ButtonDefaults.outlinedButtonColors(),
                    elevation = null,
                    border = ButtonDefaults.outlinedButtonBorder(),
                    onClick = {
                        onYubiKeyButtonClick?.invoke()
                    },
                    contentPadding = PaddingValues(16.dp),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.KeyVaultYubiKey,
                        contentDescription = null,
                    )
                }
            }
        }
    }
}

@Composable
fun UnlockScreenTheVaultIsLockedTitle(
    modifier: Modifier = Modifier,
) {
    Text(
        modifier = modifier,
        textAlign = TextAlign.Center,
        text = stringResource(Res.string.unlock_header_text),
        style = MaterialTheme.typography.bodyLarge,
    )
}

@Composable
inline fun ColumnScope.UnlockScreenContainer(
    top: @Composable () -> Unit,
    center: @Composable () -> Unit,
    bottom: @Composable () -> Unit,
) {
    top()
    Spacer(Modifier.height(unlockScreenTitlePadding))
    center()
    Spacer(Modifier.height(unlockScreenActionPadding))
    bottom()
}
