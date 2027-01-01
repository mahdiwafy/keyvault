package com.mahdiwafy.keyvault.feature.home.settings.component

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Pin
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.mahdiwafy.keyvault.common.io.bind
import com.mahdiwafy.keyvault.common.model.FingerprintPin
import com.mahdiwafy.keyvault.common.model.MasterSession
import com.mahdiwafy.keyvault.common.model.ToastMessage
import com.mahdiwafy.keyvault.common.service.vault.FingerprintReadWriteRepository
import com.mahdiwafy.keyvault.common.usecase.GetVaultSession
import com.mahdiwafy.keyvault.common.usecase.ShowMessage
import com.mahdiwafy.keyvault.common.usecase.impl.PinUnlockService
import com.mahdiwafy.keyvault.feature.confirmation.elevatedaccess.ElevatedAccessResult
import com.mahdiwafy.keyvault.feature.confirmation.elevatedaccess.ElevatedAccessRoute
import com.mahdiwafy.keyvault.feature.home.settings.KgAction
import com.mahdiwafy.keyvault.feature.home.settings.KgSwitch
import com.mahdiwafy.keyvault.feature.home.settings.LocalSettingPaneComponents
import com.mahdiwafy.keyvault.feature.loading.getErrorReadableMessage
import com.mahdiwafy.keyvault.feature.navigation.LocalNavigationController
import com.mahdiwafy.keyvault.feature.navigation.NavigationIntent
import com.mahdiwafy.keyvault.feature.navigation.registerRouteResultReceiver
import com.mahdiwafy.keyvault.feature.navigation.state.TranslatorScope
import com.mahdiwafy.keyvault.platform.LocalLeContext
import com.mahdiwafy.keyvault.res.*
import com.mahdiwafy.keyvault.res.Res
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource
import org.koin.core.scope.Scope

/**
 * PIN unlock setting. Setting, changing or removing the PIN always
 * requires a fresh master password / biometric confirmation through
 * the elevated-access dialog, so an unlocked-but-unattended vault
 * cannot silently gain (or lose) a PIN.
 */
fun settingPinUnlockProvider(koinScope: Scope): SettingComponent {
    val service = koinScope.get<PinUnlockService>()
    val showMessage = koinScope.get<ShowMessage>()
    return combine(
        koinScope.get<FingerprintReadWriteRepository>().get(),
        koinScope.get<GetVaultSession>()(),
    ) { tokens, session ->
        if (tokens == null || session !is MasterSession.Key) return@combine null
        SettingIi(
            search = SettingIi.Search(
                group = "pin",
                tokens = listOf("pin", "unlock", "pin unlock"),
            ),
        ) {
            PinUnlockSetting(
                pinSet = tokens.pin != null,
                service = service,
                showMessage = showMessage,
            )
        }
    }
}

@Composable
private fun PinUnlockSetting(
    pinSet: Boolean,
    service: PinUnlockService,
    showMessage: ShowMessage,
) {
    val scope = rememberCoroutineScope()
    val navigation = LocalNavigationController.current
    val context = LocalLeContext
    var busy by remember { mutableStateOf(false) }
    var showSetPinDialog by remember { mutableStateOf(false) }

    fun runGuarded(block: suspend () -> Unit) {
        if (busy) return
        val route = registerRouteResultReceiver(
            route = ElevatedAccessRoute(),
        ) { result ->
            if (result is ElevatedAccessResult.Allow) {
                busy = true
                scope.launch {
                    try {
                        block()
                    } catch (error: CancellationException) {
                        throw error
                    } catch (error: Exception) {
                        val readable = getErrorReadableMessage(
                            error,
                            TranslatorScope.of(context),
                        )
                        showMessage.copy(
                            ToastMessage(
                                type = ToastMessage.Type.ERROR,
                                title = readable.title,
                                text = readable.text,
                            ),
                        )
                    } finally {
                        busy = false
                    }
                }
            }
        }
        navigation.queue(NavigationIntent.NavigateToRoute(route))
    }

    Column {
        LocalSettingPaneComponents.current.KgSwitch(
            icon = Icons.Outlined.Pin,
            title = stringResource(Res.string.pin_unlock_title),
            text = stringResource(Res.string.pin_unlock_description),
            checked = pinSet,
            onCheckedChange = if (busy) {
                null
            } else {
                { enabled ->
                    if (enabled) {
                        // Confirm identity first, then ask for the PIN.
                        runGuarded { showSetPinDialog = true }
                    } else {
                        runGuarded { service.disable().bind() }
                    }
                }
            },
        )
        if (pinSet) {
            LocalSettingPaneComponents.current.KgAction(
                icon = Icons.Outlined.Pin,
                title = stringResource(Res.string.pin_unlock_change_title),
                text = stringResource(Res.string.pin_unlock_change_description),
                onClick = if (busy) {
                    null
                } else {
                    { runGuarded { showSetPinDialog = true } }
                },
            )
        }
    }

    if (showSetPinDialog) {
        SetPinDialog(
            onDismiss = { showSetPinDialog = false },
            onConfirm = { pin ->
                showSetPinDialog = false
                busy = true
                scope.launch {
                    try {
                        service.setPin(pin).bind()
                    } catch (error: CancellationException) {
                        throw error
                    } catch (error: Exception) {
                        val readable = getErrorReadableMessage(
                            error,
                            TranslatorScope.of(context),
                        )
                        showMessage.copy(
                            ToastMessage(
                                type = ToastMessage.Type.ERROR,
                                title = readable.title,
                                text = readable.text,
                            ),
                        )
                    } finally {
                        busy = false
                    }
                }
            },
        )
    }
}

@Composable
private fun SetPinDialog(
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit,
) {
    var pin by remember { mutableStateOf("") }
    var confirmation by remember { mutableStateOf("") }
    val valid = FingerprintPin.isValidPin(pin) && pin == confirmation
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(Res.string.pin_unlock_set_title)) },
        text = {
            Column {
                Text(stringResource(Res.string.pin_unlock_set_description))
                OutlinedTextField(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 16.dp),
                    value = pin,
                    onValueChange = { value ->
                        pin = value.filter { it.isDigit() }
                            .take(FingerprintPin.MAX_PIN_LENGTH)
                    },
                    label = { Text(stringResource(Res.string.pin_unlock_label)) },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.NumberPassword,
                    ),
                )
                OutlinedTextField(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp),
                    value = confirmation,
                    onValueChange = { value ->
                        confirmation = value.filter { it.isDigit() }
                            .take(FingerprintPin.MAX_PIN_LENGTH)
                    },
                    label = { Text(stringResource(Res.string.pin_unlock_confirm_label)) },
                    singleLine = true,
                    isError = confirmation.isNotEmpty() && confirmation != pin,
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.NumberPassword,
                    ),
                )
            }
        },
        confirmButton = {
            TextButton(
                enabled = valid,
                onClick = { onConfirm(pin) },
            ) {
                Text(stringResource(Res.string.pin_unlock_set_action))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(Res.string.cancel))
            }
        },
    )
}
