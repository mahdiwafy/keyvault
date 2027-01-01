package com.mahdiwafy.keyvault.feature.auth.bitwarden

import com.mahdiwafy.keyvault.common.exception.ApiException
import com.mahdiwafy.keyvault.common.exception.HttpException
import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.io.bind
import com.mahdiwafy.keyvault.common.io.effectTap
import com.mahdiwafy.keyvault.common.io.handleErrorTap
import com.mahdiwafy.keyvault.common.io.ioEffect
import com.mahdiwafy.keyvault.common.util.flow.EventFlow
import com.mahdiwafy.keyvault.feature.auth.bitwarden.sso.BitwardenSsoRoute
import com.mahdiwafy.keyvault.feature.auth.bitwarden.twofactor.BitwardenLoginContinuation
import com.mahdiwafy.keyvault.feature.auth.bitwarden.twofactor.BitwardenLoginTwofaRoute
import com.mahdiwafy.keyvault.feature.auth.bitwarden.twofactor.BitwardenPasswordLoginContinuation
import com.mahdiwafy.keyvault.feature.auth.common.Validated
import com.mahdiwafy.keyvault.feature.editor.AccountSetupExitGuard
import com.mahdiwafy.keyvault.feature.loading.LoadingTask
import com.mahdiwafy.keyvault.platform.parcelize.LeParcelable
import com.mahdiwafy.keyvault.platform.parcelize.LeParcelize
import com.mahdiwafy.keyvault.provider.bitwarden.ServerEnv
import com.mahdiwafy.keyvault.provider.bitwarden.ServerTwoFactorToken
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.internal.AddAccount
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.internal.BitwardenDeviceLoginService
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.internal.DeviceLoginExpiredException
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.internal.DeviceLoginPoll
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.internal.DeviceLoginRequest
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.internal.RequestEmailTfa
import io.ktor.http.HttpStatusCode
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlin.time.Clock
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds

@LeParcelize
data class IdentityRequestFingerprint(
    val email: String,
    val password: String,
    // env
    val baseUrl: String = "",
    val identityUrl: String = "",
) : LeParcelable {
    override fun toString() = "IdentityRequestFingerprint([redacted])"
}

internal enum class BitwardenLoginBlockedBy {
    EMAIL,
    PASSWORD,
    CLIENT_SECRET,
    CUSTOM_ENV,
    EXECUTING,
}

internal fun getBitwardenLoginBlockedBy(
    validatedEmail: Validated<String>,
    validatedPassword: Validated<String>?,
    validatedClientSecret: Validated<String>?,
    showCustomEnv: Boolean,
    outputError: Boolean,
    taskIsExecuting: Boolean,
): BitwardenLoginBlockedBy? = when {
    taskIsExecuting -> BitwardenLoginBlockedBy.EXECUTING
    validatedEmail is Validated.Failure -> BitwardenLoginBlockedBy.EMAIL
    validatedPassword is Validated.Failure -> BitwardenLoginBlockedBy.PASSWORD
    validatedClientSecret is Validated.Failure -> BitwardenLoginBlockedBy.CLIENT_SECRET
    showCustomEnv && outputError -> BitwardenLoginBlockedBy.CUSTOM_ENV
    else -> null
}

/** Both sign-in methods take a fresh snapshot at click time, including the selected region. */
internal class LoginSubmission(
    private val args: BitwardenLoginRoute.Args,
    private val credentials: LoginCredentialsForm,
    private val server: LoginServerForm,
    private val actionExecutor: LoadingTask,
    private val addAccount: AddAccount,
    private val requestEmailTfa: RequestEmailTfa,
    private val guard: AccountSetupExitGuard,
    certificate: LoginCertificate,
    /** `null` when login with device is not offered in this flow. */
    private val deviceLoginService: BitwardenDeviceLoginService? = null,
    /** Runs the polling loop off the loading executor. */
    private val launch: (suspend () -> Unit) -> Unit = {},
) {
    private val onSuccessFlow = EventFlow<Unit>()
    private val onErrorFlow = EventFlow<BitwardenLoginEvent.Error>()
    private val onSsoFlow = EventFlow<BitwardenSsoRoute.Args>()

    val effects = LoginState.SideEffect(
        filePickerIntentFlow = certificate.picker,
        onSuccessFlow = onSuccessFlow,
        onErrorFlow = onErrorFlow,
        onSsoFlow = onSsoFlow,
    )

    private val deviceLoginSink = MutableStateFlow<DeviceLoginState?>(null)
    val deviceLogin: StateFlow<DeviceLoginState?> = deviceLoginSink.asStateFlow()

    /** Bumped to stop a polling loop (cancel, success, failure). */
    private var deviceLoginGeneration = 0

    val isDeviceLoginAvailable: Boolean get() = deviceLoginService != null

    fun deviceLogin(region: BitwardenLoginRegion) {
        val service = deviceLoginService ?: return
        if (deviceLoginSink.value != null) return
        val env = server.capture(region) ?: return
        val email = credentials.captureEmail() ?: return
        val generation = ++deviceLoginGeneration
        launch {
            try {
                val request = service.start(env, email).bind()
                if (generation != deviceLoginGeneration) return@launch
                deviceLoginSink.value = DeviceLoginState(
                    fingerprint = request.fingerprint,
                    onCancel = { cancelDeviceLogin() },
                )
                try {
                    pollDeviceLogin(service, request, generation)
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    if (generation == deviceLoginGeneration) {
                        deviceLoginSink.value = null
                        reportDeviceLoginError(e, env, email, request)
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                if (generation == deviceLoginGeneration) {
                    deviceLoginSink.value = null
                    reportDeviceLoginError(e, env, email, request = null)
                }
            }
        }
    }

    private fun cancelDeviceLogin() {
        deviceLoginGeneration++
        deviceLoginSink.value = null
    }

    private suspend fun pollDeviceLogin(
        service: BitwardenDeviceLoginService,
        request: DeviceLoginRequest,
        generation: Int,
    ) {
        // Official requests expire after 15 minutes; Vaultwarden
        // honours approvals for 5. Poll until the server says the
        // request is gone, at most the official lifetime.
        val deadline = Clock.System.now() + DEVICE_LOGIN_TIMEOUT
        while (generation == deviceLoginGeneration) {
            when (service.poll(args.accountId, request).bind()) {
                is DeviceLoginPoll.SignedIn -> {
                    deviceLoginGeneration++
                    deviceLoginSink.value = null
                    guard.authenticated()
                    onSuccessFlow.emit(Unit)
                    return
                }

                DeviceLoginPoll.Pending -> Unit
            }
            if (Clock.System.now() >= deadline) {
                throw DeviceLoginExpiredException()
            }
            delay(DEVICE_LOGIN_POLL_INTERVAL)
        }
    }

    private fun reportDeviceLoginError(
        error: Exception,
        env: ServerEnv,
        email: String,
        request: DeviceLoginRequest?,
    ) {
        val service = deviceLoginService
        val twoFa = (error as? ApiException)?.type
            as? ApiException.Type.TwoFaRequired
        if (twoFa != null && service != null && request != null) {
            // Two-step login still applies after device approval.
            onErrorFlow.emit(
                BitwardenLoginEvent.Error.OtpRequired(
                    BitwardenLoginTwofaRoute.Args(
                        providers = twoFa.providers,
                        email = email,
                        env = env,
                        continuation = BitwardenDeviceLoginContinuation(
                            service = service,
                            accountId = args.accountId,
                            request = request,
                        ),
                    ),
                ),
            )
            return
        }
        val readable = if (
            error is HttpException && error.statusCode == HttpStatusCode.NotFound
        ) {
            // The server dropped the request: it expired, or this
            // device is not known for the account yet.
            DeviceLoginExpiredException()
        } else {
            error
        }
        // Surface through the loading executor's error toast.
        actionExecutor.execute(ioEffect<Unit> { throw readable })
    }

    fun sso(region: BitwardenLoginRegion) {
        val request = BitwardenSsoRoute.Args(
            accountId = args.accountId,
            env = server.capture(region) ?: return,
            email = credentials.captureEmail() ?: return,
        )
        onSsoFlow.emit(request)
    }

    fun login(region: BitwardenLoginRegion) {
        val env = server.capture(region) ?: return
        val input = credentials.capture(env) ?: return
        val io = addAccount(args.accountId, env, null, input.clientSecret, input.email, input.password)
            .handleErrorTap { error ->
                if (error is ApiException) handleError(error, input, env)
            }
            .effectTap {
                guard.authenticated()
                onSuccessFlow.emit(Unit)
            }
        actionExecutor.execute(io)
    }

    private fun handleError(
        error: ApiException,
        input: LoginCredentials,
        env: ServerEnv,
    ) {
        when (val t = error.type) {
            is ApiException.Type.TwoFaRequired -> {
                val continuation = BitwardenPasswordLoginContinuation(
                    addAccount = addAccount,
                    requestEmailTfa = requestEmailTfa,
                    accountId = args.accountId,
                    env = env,
                    clientSecret = input.clientSecret,
                    email = input.email,
                    password = input.password,
                )
                val otpRequiredArgs = BitwardenLoginTwofaRoute.Args(
                    providers = t.providers,
                    email = input.email,
                    env = env,
                    continuation = continuation,
                )
                val event = BitwardenLoginEvent.Error.OtpRequired(otpRequiredArgs)
                onErrorFlow.emit(event)
            }

            is ApiException.Type.CaptchaRequired -> credentials.requireClientSecret(input, env)

            else -> credentials.password.setText("")
        }
    }
}

private val DEVICE_LOGIN_TIMEOUT = 15.minutes
private val DEVICE_LOGIN_POLL_INTERVAL = 2.seconds

/** Continues a login with device after the two-step challenge. */
internal class BitwardenDeviceLoginContinuation(
    private val service: BitwardenDeviceLoginService,
    private val accountId: String?,
    private val request: DeviceLoginRequest,
) : BitwardenLoginContinuation {
    override fun authenticate(token: ServerTwoFactorToken?): IO<Unit> =
        ioEffect {
            when (service.poll(accountId, request, token).bind()) {
                is DeviceLoginPoll.SignedIn -> Unit
                DeviceLoginPoll.Pending -> throw DeviceLoginExpiredException()
            }
        }

    override fun resendEmail(): IO<Unit> = service.resendEmail(request)
}
