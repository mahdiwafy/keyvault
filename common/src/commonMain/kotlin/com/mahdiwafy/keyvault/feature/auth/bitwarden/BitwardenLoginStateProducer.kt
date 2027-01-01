package com.mahdiwafy.keyvault.feature.auth.bitwarden

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import com.mahdiwafy.keyvault.common.model.Loadable
import com.mahdiwafy.keyvault.common.service.file.FileService
import com.mahdiwafy.keyvault.common.usecase.CipherUnsecureUrlCheck
import com.mahdiwafy.keyvault.common.usecase.DateFormatter
import com.mahdiwafy.keyvault.feature.confirmation.ConfirmationRouteFactory
import com.mahdiwafy.keyvault.feature.editor.AccountSetupExitGuard
import com.mahdiwafy.keyvault.feature.editor.DraftFieldScope
import com.mahdiwafy.keyvault.feature.navigation.state.RememberStateFlowScope
import com.mahdiwafy.keyvault.feature.navigation.state.produceScreenState
import com.mahdiwafy.keyvault.platform.CurrentPlatform
import com.mahdiwafy.keyvault.platform.util.hasBrowser
import com.mahdiwafy.keyvault.provider.bitwarden.transport.MutualTlsService
import com.mahdiwafy.keyvault.provider.bitwarden.transport.MutualTlsSystemStore
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.DiscoverBitwardenServer
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.internal.AddAccount
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.internal.BitwardenDeviceLoginService
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.internal.RequestEmailTfa
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import org.koin.compose.currentKoinScope

private const val DEFAULT_SCREEN_KEY = "bitwardenlogin"

/** Session-scoped dependencies replaced before a vault session exists (first run). */
class BitwardenLoginOverrides(
    val addAccount: AddAccount,
    val requestEmailTfa: RequestEmailTfa,
    val mutualTlsService: MutualTlsService,
)

@Composable
fun produceBitwardenLoginScreenState(
    args: BitwardenLoginRoute.Args,
    screenKey: String = DEFAULT_SCREEN_KEY,
    overrides: BitwardenLoginOverrides? = null,
): Loadable<LoginState> = with(currentKoinScope()) {
    produceBitwardenLoginScreenState(
        addAccount = overrides?.addAccount ?: get(),
        requestEmailTfa = overrides?.requestEmailTfa ?: get(),
        // Login with device needs the vault session to save the
        // account (and a local vault password on first run, which
        // it does not enter), so first run does not offer it.
        deviceLoginService = if (overrides == null) get() else null,
        // SSO needs a navigation router, which only exists inside the vault.
        isSsoAvailable = overrides == null,
        cipherUnsecureUrlCheck = get(),
        dateFormatter = get(),
        fileService = get(),
        mutualTlsService = overrides?.mutualTlsService ?: get(),
        confirmationRouteFactory = get(),
        discoverBitwardenServer = get(),
        args = args,
        screenKey = screenKey,
        // Bound only on some platforms. Resolve once: Koin reports a missing binding by throwing.
        mutualTlsSystemStore = remember(this) { getOrNull<MutualTlsSystemStore>() },
    )
}

@OptIn(ExperimentalCoroutinesApi::class)
@Composable
fun produceBitwardenLoginScreenState(
    addAccount: AddAccount,
    requestEmailTfa: RequestEmailTfa,
    isSsoAvailable: Boolean,
    deviceLoginService: BitwardenDeviceLoginService? = null,
    cipherUnsecureUrlCheck: CipherUnsecureUrlCheck,
    dateFormatter: DateFormatter,
    fileService: FileService,
    mutualTlsService: MutualTlsService,
    confirmationRouteFactory: ConfirmationRouteFactory,
    discoverBitwardenServer: DiscoverBitwardenServer,
    args: BitwardenLoginRoute.Args,
    screenKey: String = DEFAULT_SCREEN_KEY,
    /** `null` hides the option to choose a certificate of the system. */
    mutualTlsSystemStore: MutualTlsSystemStore?,
): Loadable<LoginState> = produceScreenState(
    initial = Loadable.Loading,
    key = screenKey,
    args = arrayOf(
        addAccount,
        requestEmailTfa,
        args,
        screenKey,
    ),
) {
    bitwardenLoginStateProducer(
        addAccount = addAccount,
        requestEmailTfa = requestEmailTfa,
        isSsoAvailable = isSsoAvailable,
        deviceLoginService = deviceLoginService,
        cipherUnsecureUrlCheck = cipherUnsecureUrlCheck,
        dateFormatter = dateFormatter,
        fileService = fileService,
        mutualTlsService = mutualTlsService,
        confirmationRouteFactory = confirmationRouteFactory,
        discoverBitwardenServer = discoverBitwardenServer,
        args = args,
        mutualTlsSystemStore = mutualTlsSystemStore,
    )
}

suspend fun RememberStateFlowScope.bitwardenLoginStateProducer(
    addAccount: AddAccount,
    requestEmailTfa: RequestEmailTfa,
    /** `false` when this flow cannot add an account with SSO. */
    isSsoAvailable: Boolean,
    /** `null` when login with device is not offered in this flow. */
    deviceLoginService: BitwardenDeviceLoginService? = null,
    cipherUnsecureUrlCheck: CipherUnsecureUrlCheck,
    dateFormatter: DateFormatter,
    fileService: FileService,
    mutualTlsService: MutualTlsService,
    confirmationRouteFactory: ConfirmationRouteFactory,
    discoverBitwardenServer: DiscoverBitwardenServer,
    args: BitwardenLoginRoute.Args,
    /** `null` hides the option to choose a certificate of the system. */
    mutualTlsSystemStore: MutualTlsSystemStore? = null,
): Flow<Loadable<LoginState>> = with(
    DraftFieldScope(
        parent = this,
        screenScope = screenScope,
        shared = setOf(LoginCredentialsForm.CHALLENGE),
        prefix = "",
    ),
) {
    val actionExecutor = screenExecutor()
    val envReadOnlyFlow = actionExecutor.isExecutingFlow
        .map { executing ->
            executing || !args.envEditable
        }
        .distinctUntilChanged()
    val certificate = loginCertificate(
        initial = args.env.mutualTls,
        envReadOnlyFlow = envReadOnlyFlow,
        dateFormatter = dateFormatter,
        fileService = fileService,
        mutualTlsService = mutualTlsService,
        mutualTlsSystemStore = mutualTlsSystemStore,
        confirmationRouteFactory = confirmationRouteFactory,
    )
    val guard = AccountSetupExitGuard(this) {
        val edited = edits().keys
        certificate.current.value != args.env.mutualTls || edited.any { key ->
            args.accountId == null || key != LoginCredentialsForm.PASSWORD
        }
    }

    val credentialsForm = LoginCredentialsForm(this, args)
    val server = loginServerForm(
        args = args,
        emailHandle = credentialsForm.email,
        certificate = certificate,
        envReadOnlyFlow = envReadOnlyFlow,
        actionExecutor = actionExecutor,
        discoverBitwardenServer = discoverBitwardenServer,
        cipherUnsecureUrlCheck = cipherUnsecureUrlCheck,
        confirmationRouteFactory = confirmationRouteFactory,
    )
    val submission = LoginSubmission(
        args, credentialsForm, server, actionExecutor, addAccount, requestEmailTfa, guard, certificate,
        deviceLoginService = deviceLoginService,
        launch = { block -> action(block) },
    )
    val editor = combine(changes, guard.question, certificate.current) { _, _, _ -> guard.state() }
    loginPresentation(
        args, credentialsForm, server, submission, isSsoAvailable && CurrentPlatform.hasBrowser(), actionExecutor,
    ).combine(editor) { state, exit ->
        Loadable.Ok(state.copy(editor = exit, onAuthenticated = guard::authenticated))
    }
}
