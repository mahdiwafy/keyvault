package com.mahdiwafy.keyvault.feature.auth.userverification

import androidx.compose.runtime.Composable
import com.mahdiwafy.keyvault.common.exception.PinUnlockException
import com.mahdiwafy.keyvault.common.exception.YubiKeyAuthCanceledException
import com.mahdiwafy.keyvault.common.io.attempt
import com.mahdiwafy.keyvault.common.io.bind
import com.mahdiwafy.keyvault.common.io.effectTap
import com.mahdiwafy.keyvault.common.io.ioRaise
import com.mahdiwafy.keyvault.common.io.toIO
import com.mahdiwafy.keyvault.common.model.BiometricAuthException
import com.mahdiwafy.keyvault.common.model.BiometricAuthPromptSimple
import com.mahdiwafy.keyvault.common.model.BiometricStatus
import com.mahdiwafy.keyvault.common.model.Loadable
import com.mahdiwafy.keyvault.common.model.PureBiometricAuthPrompt
import com.mahdiwafy.keyvault.common.model.ToastMessage
import com.mahdiwafy.keyvault.common.model.YubiKeyAuthPrompt
import com.mahdiwafy.keyvault.common.usecase.BiometricStatusUseCase
import com.mahdiwafy.keyvault.common.usecase.ConfirmAccessByPasswordUseCase
import com.mahdiwafy.keyvault.common.usecase.ConfirmAccessByYubiKeyRequest
import com.mahdiwafy.keyvault.common.service.vault.FingerprintReadWriteRepository
import com.mahdiwafy.keyvault.common.usecase.ConfirmAccessByYubiKeyUseCase
import com.mahdiwafy.keyvault.common.usecase.GetBiometricRequireConfirmation
import com.mahdiwafy.keyvault.common.usecase.WindowCoroutineScope
import com.mahdiwafy.keyvault.common.usecase.impl.PinUnlockService
import com.mahdiwafy.keyvault.common.util.flow.EventFlow
import com.mahdiwafy.keyvault.feature.auth.common.TextFieldModel
import com.mahdiwafy.keyvault.feature.auth.common.Validated
import com.mahdiwafy.keyvault.feature.auth.common.textFieldHandle
import com.mahdiwafy.keyvault.feature.auth.common.util.validatedPassword
import com.mahdiwafy.keyvault.feature.keyvault.unlock.UnlockState
import com.mahdiwafy.keyvault.feature.loading.LoadingTask
import com.mahdiwafy.keyvault.feature.localization.TextHolder
import com.mahdiwafy.keyvault.feature.navigation.state.RememberStateFlowScope
import com.mahdiwafy.keyvault.feature.navigation.state.produceScreenState
import com.mahdiwafy.keyvault.res.*
import com.mahdiwafy.keyvault.res.Res
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.shareIn
import org.koin.compose.currentKoinScope

private const val DEFAULT_PASSWORD = ""

/**
 * How long the prompt streams stay alive after the last collector goes away, so a
 * brief recomposition does not drop a prompt that is already on screen.
 */
private const val PROMPT_SHARE_TIMEOUT_MS = 5000L

@Composable
fun produceUserVerificationState(
    onAuthenticated: () -> Unit,
): UserVerificationState = with(currentKoinScope()) {
    produceUserVerificationState(
        onAuthenticated = onAuthenticated,
        biometricStatusUseCase = get(),
        getBiometricRequireConfirmation = get(),
        confirmAccessByPasswordUseCase = get(),
        confirmAccessByYubiKeyUseCase = get(),
        fingerprints = get(),
        pinUnlockService = get(),
        windowCoroutineScope = get(),
    )
}

@Composable
fun produceUserVerificationState(
    onAuthenticated: () -> Unit,
    biometricStatusUseCase: BiometricStatusUseCase,
    getBiometricRequireConfirmation: GetBiometricRequireConfirmation,
    confirmAccessByPasswordUseCase: ConfirmAccessByPasswordUseCase,
    confirmAccessByYubiKeyUseCase: ConfirmAccessByYubiKeyUseCase,
    fingerprints: FingerprintReadWriteRepository,
    pinUnlockService: PinUnlockService,
    windowCoroutineScope: WindowCoroutineScope,
): UserVerificationState = produceScreenState(
    key = "user_verification",
    initial = UserVerificationState(),
    args = arrayOf(
        windowCoroutineScope,
    ),
) {
    userVerificationStateProducer(
        onAuthenticated = onAuthenticated,
        biometricStatusUseCase = biometricStatusUseCase,
        getBiometricRequireConfirmation = getBiometricRequireConfirmation,
        confirmAccessByPasswordUseCase = confirmAccessByPasswordUseCase,
        confirmAccessByYubiKeyUseCase = confirmAccessByYubiKeyUseCase,
        fingerprints = fingerprints,
        pinUnlockService = pinUnlockService,
    )
}

suspend fun RememberStateFlowScope.userVerificationStateProducer(
    onAuthenticated: () -> Unit,
    biometricStatusUseCase: BiometricStatusUseCase,
    getBiometricRequireConfirmation: GetBiometricRequireConfirmation,
    confirmAccessByPasswordUseCase: ConfirmAccessByPasswordUseCase,
    confirmAccessByYubiKeyUseCase: ConfirmAccessByYubiKeyUseCase,
    fingerprints: FingerprintReadWriteRepository,
    pinUnlockService: PinUnlockService,
): Flow<UserVerificationState> {
    val executor = screenExecutor()
    val passwordHandle = textFieldHandle("password", initial = DEFAULT_PASSWORD)
    val pinHandle = textFieldHandle("pin", initial = DEFAULT_PASSWORD)
    val pinModeSink = MutableStateFlow(false)
    // Which protectors exist decides the options: weak biometric (face)
    // only when the user enabled it, PIN only when one is set.
    val tokens = fingerprints.get().first()

    val biometric = buildBiometricArm(
        executor = executor,
        biometricStatusUseCase = biometricStatusUseCase,
        getBiometricRequireConfirmation = getBiometricRequireConfirmation,
        weakEnabled = tokens?.weakBiometric != null,
        onAuthenticated = onAuthenticated,
    )
    val yubiKey = buildYubiKeyArm(
        executor = executor,
        confirmAccessByYubiKeyUseCase = confirmAccessByYubiKeyUseCase,
        onAuthenticated = onAuthenticated,
    )
    val sideEffects = UnlockState.SideEffects(
        showBiometricPromptFlow = biometric.promptFlow,
        showYubiKeyPromptFlow = yubiKey.promptFlow,
    )

    return combine(
        passwordHandle.sink
            .map { cell -> cell to validatedPassword(cell.text) },
        pinHandle.sink,
        pinModeSink,
        executor.isExecutingFlow,
    ) { (passwordCell, validatedPassword), pinCell, pinMode, taskExecuting ->
        val content = UserVerificationState.Content(
            biometric = biometric.state(taskExecuting),
            yubiKey = yubiKey.state(taskExecuting),
            pin = if (tokens?.pin == null) {
                null
            } else {
                UserVerificationState.Pin(
                    field = TextFieldModel.of(
                        cell = pinCell,
                        handle = pinHandle,
                        validated = validatedPassword(pinCell.text),
                    ),
                    isPinMode = pinMode,
                    onUsePin = { pinModeSink.value = true },
                    onUseMasterPassword = { pinModeSink.value = false },
                    onVerify = createPinVerifyOrNull(
                        pin = pinCell.text,
                        taskExecuting = taskExecuting,
                        executor = executor,
                        pinUnlockService = pinUnlockService,
                        onAuthenticated = onAuthenticated,
                    ),
                )
            },
            sideEffects = sideEffects,
            password = TextFieldModel.of(
                cell = passwordCell,
                handle = passwordHandle,
                validated = validatedPassword,
            ),
            isLoading = taskExecuting,
            onVerify = createVerifyOrNull(
                validatedPassword = validatedPassword,
                taskExecuting = taskExecuting,
                executor = executor,
                confirmAccessByPasswordUseCase = confirmAccessByPasswordUseCase,
                onAuthenticated = onAuthenticated,
            ),
        )
        UserVerificationState(
            content = Loadable.Ok(content),
        )
    }
}

/**
 * One hardware verification method: the prompt stream the screen subscribes to, and
 * the button state for it.
 *
 * `null` [enabled] means the method is unavailable on this device, which is the only
 * case where the button is absent rather than merely greyed out.
 */
private class BiometricArm(
    val promptFlow: Flow<PureBiometricAuthPrompt>,
    private val enabled: UserVerificationState.Biometric?,
) {
    fun state(taskExecuting: Boolean): UserVerificationState.Biometric? = when {
        enabled == null -> null
        taskExecuting -> DISABLED
        else -> enabled
    }

    private companion object {
        val DISABLED = UserVerificationState.Biometric(onClick = null)
    }
}

/** The YubiKey twin of [BiometricArm]. */
private class YubiKeyArm(
    val promptFlow: Flow<YubiKeyAuthPrompt>,
    private val enabled: UserVerificationState.YubiKey?,
) {
    fun state(taskExecuting: Boolean): UserVerificationState.YubiKey? = when {
        enabled == null -> null
        taskExecuting -> DISABLED
        else -> enabled
    }

    private companion object {
        val DISABLED = UserVerificationState.YubiKey(onClick = null)
    }
}

private suspend fun RememberStateFlowScope.buildBiometricArm(
    executor: LoadingTask,
    biometricStatusUseCase: BiometricStatusUseCase,
    getBiometricRequireConfirmation: GetBiometricRequireConfirmation,
    weakEnabled: Boolean,
    onAuthenticated: () -> Unit,
): BiometricArm {
    val prompt = createBiometricPromptOrNull(
        executor = executor,
        biometricStatusUseCase = biometricStatusUseCase,
        getBiometricRequireConfirmation = getBiometricRequireConfirmation,
        weakEnabled = weakEnabled,
        onAuthenticated = onAuthenticated,
    )
    val sink = EventFlow<PureBiometricAuthPrompt>()
    val promptFlow = sink
        // Automatically emit the prompt on first show
        // of the user interface.
        .onStart {
            if (prompt != null) {
                emit(prompt)
            }
        }
        .shareIn(screenScope, SharingStarted.WhileSubscribed(PROMPT_SHARE_TIMEOUT_MS))
    return BiometricArm(
        promptFlow = promptFlow,
        enabled = prompt?.let { available ->
            UserVerificationState.Biometric(
                onClick = {
                    sink.emit(available)
                },
                weak = available.weak,
            )
        },
    )
}

private suspend fun RememberStateFlowScope.buildYubiKeyArm(
    executor: LoadingTask,
    confirmAccessByYubiKeyUseCase: ConfirmAccessByYubiKeyUseCase,
    onAuthenticated: () -> Unit,
): YubiKeyArm {
    val request = confirmAccessByYubiKeyUseCase()
        .attempt()
        .bind()
        .getOrNull()
    val sink = EventFlow<YubiKeyAuthPrompt>()
    val promptFlow = sink
        .shareIn(screenScope, SharingStarted.WhileSubscribed(PROMPT_SHARE_TIMEOUT_MS))
    return YubiKeyArm(
        promptFlow = promptFlow,
        enabled = request?.let { available ->
            UserVerificationState.YubiKey(
                onClick = {
                    val prompt = createYubiKeyPrompt(
                        request = available,
                        executor = executor,
                        onAuthenticated = onAuthenticated,
                    )
                    sink.emit(prompt)
                },
            )
        },
    )
}

/**
 * The password path: `null` while the password is invalid or another attempt is
 * already running, which is what keeps the button disabled.
 */
private fun RememberStateFlowScope.createVerifyOrNull(
    validatedPassword: Validated<String>,
    taskExecuting: Boolean,
    executor: LoadingTask,
    confirmAccessByPasswordUseCase: ConfirmAccessByPasswordUseCase,
    onAuthenticated: () -> Unit,
): (() -> Unit)? {
    val error = (validatedPassword as? Validated.Failure)?.error
    if (error != null || taskExecuting) {
        return null
    }
    return {
        val io = confirmAccessByPasswordUseCase(validatedPassword.model)
            .effectTap { success ->
                if (success) {
                    onAuthenticated()
                } else {
                    val message = ToastMessage(
                        title = translate(Res.string.error_incorrect_password),
                        type = ToastMessage.Type.ERROR,
                    )
                    message(message)
                }
            }
        executor.execute(io)
    }
}

private suspend fun createBiometricPromptOrNull(
    executor: LoadingTask,
    biometricStatusUseCase: BiometricStatusUseCase,
    getBiometricRequireConfirmation: GetBiometricRequireConfirmation,
    weakEnabled: Boolean,
    onAuthenticated: () -> Unit,
): BiometricAuthPromptSimple? {
    val biometricStatus = biometricStatusUseCase()
        .toIO()
        .attempt()
        .bind()
        .getOrNull()
    val available = biometricStatus as? BiometricStatus.Available
        ?: return null
    // Face unlock joins the same prompt only when the user enabled the
    // weak-biometric protector; a device with only weak biometrics and
    // no protector gets no biometric option here.
    val weak = weakEnabled && available.weakAvailable
    if (!available.strongAvailable && !weak) {
        return null
    }
    val requireConfirmation = getBiometricRequireConfirmation()
        .first()
    return createPrompt(
        executor = executor,
        requireConfirmation = requireConfirmation,
        weak = weak,
        fn = onAuthenticated,
    )
}

private fun createYubiKeyPrompt(
    request: ConfirmAccessByYubiKeyRequest,
    executor: LoadingTask,
    onAuthenticated: () -> Unit,
): YubiKeyAuthPrompt = YubiKeyAuthPrompt(
    slot = request.slot,
    challenge = request.challenge,
    onComplete = { result ->
        result.fold(
            ifLeft = { exception ->
                if (exception is YubiKeyAuthCanceledException) {
                    return@fold
                }

                val io = ioRaise<Unit>(exception)
                executor.execute(io)
            },
            ifRight = { response ->
                val io = request.confirm(response)
                    .effectTap {
                        onAuthenticated()
                    }
                executor.execute(io)
            },
        )
    },
)

private fun createPrompt(
    executor: LoadingTask,
    requireConfirmation: Boolean,
    weak: Boolean,
    fn: () -> Unit,
): BiometricAuthPromptSimple = BiometricAuthPromptSimple(
    title = TextHolder.Res(Res.string.elevatedaccess_biometric_auth_confirm_title),
    requireConfirmation = requireConfirmation,
    weak = weak,
    onComplete = { result ->
        result.fold(
            ifLeft = { exception ->
                when (exception.code) {
                    BiometricAuthException.ERROR_CANCELED,
                    BiometricAuthException.ERROR_USER_CANCELED,
                    BiometricAuthException.ERROR_NEGATIVE_BUTTON,
                    -> return@fold
                }

                val io = ioRaise<Unit>(exception)
                executor.execute(io)
            },
            ifRight = {
                fn.invoke()
            },
        )
    },
)

/**
 * The PIN path: decrypting the PIN protector proves presence, exactly
 * like PIN unlock. A wrong PIN counts against the protector's attempt
 * limit, so verification can never be brute-forced past it.
 */
private fun RememberStateFlowScope.createPinVerifyOrNull(
    pin: String,
    taskExecuting: Boolean,
    executor: LoadingTask,
    pinUnlockService: PinUnlockService,
    onAuthenticated: () -> Unit,
): (() -> Unit)? {
    if (pin.isEmpty() || taskExecuting) {
        return null
    }
    return {
        val io = pinUnlockService.unlock(pin)
            .attempt()
            .effectTap { result ->
                result.fold(
                    ifLeft = { exception ->
                        val title = if (exception is PinUnlockException) {
                            Res.string.pin_unlock_error_incorrect
                        } else {
                            Res.string.error_incorrect_password
                        }
                        message(
                            ToastMessage(
                                title = translate(title),
                                type = ToastMessage.Type.ERROR,
                            ),
                        )
                    },
                    ifRight = {
                        onAuthenticated()
                    },
                )
            }
        executor.execute(io)
    }
}
