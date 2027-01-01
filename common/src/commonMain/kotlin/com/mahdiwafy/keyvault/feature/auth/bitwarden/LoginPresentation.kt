package com.mahdiwafy.keyvault.feature.auth.bitwarden

import com.mahdiwafy.keyvault.feature.auth.common.TextCell
import com.mahdiwafy.keyvault.feature.auth.common.TextFieldModel
import com.mahdiwafy.keyvault.feature.loading.LoadingTask
import com.mahdiwafy.keyvault.feature.navigation.NavigationIntent
import com.mahdiwafy.keyvault.feature.navigation.state.RememberStateFlowScope
import com.mahdiwafy.keyvault.platform.CurrentPlatform
import com.mahdiwafy.keyvault.platform.util.hasWatch
import com.mahdiwafy.keyvault.provider.bitwarden.ServerEnv
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

internal fun RememberStateFlowScope.loginPresentation(
    args: BitwardenLoginRoute.Args,
    credentialsForm: LoginCredentialsForm,
    server: LoginServerForm,
    submission: LoginSubmission,
    ssoAvailable: Boolean,
    actionExecutor: LoadingTask,
): Flow<LoginState> {
    val inputs = combine(server.environment, credentialsForm.changes) { (region, env), _ ->
        Triple(credentialsForm.validate(env), region, env)
    }
    return combine(
        inputs,
        combine(
            server.items,
            server.regions,
            server.discovery,
            submission.deviceLogin,
        ) { a, b, c, d -> ServerPresentation(a, b, c, d) },
        actionExecutor.isExecutingFlow,
    ) { (credentials, region, environmentValue), serverState, taskIsExecuting ->
        val (items, regionItems, serverDiscovery, deviceLogin) = serverState
        val fields = credentialsForm.fields(credentials, args, taskIsExecuting)
        val showCustomEnv = region is BitwardenLoginRegion.Custom
        fun allowed(sso: Boolean) = getBitwardenLoginBlockedBy(
            validatedEmail = credentials.email,
            validatedPassword = credentials.password.takeUnless { sso },
            validatedClientSecret = credentials.clientSecret.takeUnless { sso },
            showCustomEnv = showCustomEnv,
            outputError = environmentValue == null,
            taskIsExecuting = taskIsExecuting,
        ) == null
        LoginState(
            effects = submission.effects,
            email = fields.email,
            password = fields.password,
            clientSecret = fields.clientSecret,
            showCustomEnv = showCustomEnv,
            regionItems = regionItems,
            items = items,
            isLoading = taskIsExecuting,
            serverDiscovery = serverDiscovery,
            isSsoAvailable = ssoAvailable,
            onSsoClick = { submission.sso(region) }.takeIf { ssoAvailable && allowed(sso = true) },
            // Login with device needs only the email and the server,
            // like SSO; the password field is not used.
            isDeviceLoginAvailable = submission.isDeviceLoginAvailable,
            onDeviceLoginClick = { submission.deviceLogin(region) }
                .takeIf {
                    submission.isDeviceLoginAvailable &&
                        deviceLogin == null &&
                        allowed(sso = true)
                },
            deviceLogin = deviceLogin,
            onRegisterClick = registerAction(region),
            onLoginClick = { submission.login(region) }.takeIf { allowed(sso = false) },
        )
    }
}

private data class ServerPresentation(
    val items: List<LoginStateItem>,
    val regionItems: kotlinx.collections.immutable.ImmutableList<BitwardenLoginRegionItem>,
    val serverDiscovery: LoginServerDiscovery?,
    val deviceLogin: DeviceLoginState?,
)

private fun RememberStateFlowScope.registerAction(region: BitwardenLoginRegion): (() -> Unit)? {
    if (CurrentPlatform.hasWatch() || region !is BitwardenLoginRegion.Predefined) return null
    val url = when (region.region) {
        ServerEnv.Region.US -> "https://vault.bitwarden.com/#/register"
        ServerEnv.Region.EU -> "https://vault.bitwarden.eu/#/register"
    }
    return { navigate(NavigationIntent.NavigateToBrowser(url)) }
}

private class LoginFields(
    val email: TextFieldModel,
    val password: TextFieldModel,
    val clientSecret: TextFieldModel?,
)

private fun LoginCredentialsForm.fields(
    credentials: IdentityCredentials,
    args: BitwardenLoginRoute.Args,
    taskIsExecuting: Boolean,
): LoginFields {
    val emailField = TextFieldModel.of(
        cell = credentials.emailCell,
        handle = email,
        validated = credentials.email,
        onChange = email::onChange
            .takeUnless { !args.emailEditable || taskIsExecuting },
    )
    val passwordField = TextFieldModel.of(
        cell = credentials.passwordCell,
        handle = password,
        validated = credentials.password,
        onChange = password::onChange
            .takeUnless { !args.passwordEditable || taskIsExecuting },
    )
    val clientSecretField = credentials.clientSecret?.let {
        TextFieldModel.of(
            cell = credentials.clientSecretCell
                ?: TextCell(text = it.model),
            handle = clientSecret,
            validated = it,
            onChange = clientSecret::onChange
                .takeUnless { !args.clientSecretEditable || taskIsExecuting },
        )
    }
    return LoginFields(emailField, passwordField, clientSecretField)
}
