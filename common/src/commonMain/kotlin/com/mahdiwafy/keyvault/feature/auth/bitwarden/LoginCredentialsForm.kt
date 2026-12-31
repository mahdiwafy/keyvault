package com.mahdiwafy.keyvault.feature.auth.bitwarden

import com.mahdiwafy.keyvault.feature.auth.common.TextCell
import com.mahdiwafy.keyvault.feature.auth.common.Validated
import com.mahdiwafy.keyvault.feature.auth.common.textFieldHandle
import com.mahdiwafy.keyvault.feature.auth.common.util.ValidationEmail
import com.mahdiwafy.keyvault.feature.auth.common.util.ValidationPassword
import com.mahdiwafy.keyvault.feature.auth.common.util.validateEmail
import com.mahdiwafy.keyvault.feature.auth.common.util.validatePassword
import com.mahdiwafy.keyvault.feature.auth.common.util.validatedEmail
import com.mahdiwafy.keyvault.feature.auth.common.util.validatedPassword
import com.mahdiwafy.keyvault.feature.navigation.state.RememberStateFlowScope
import com.mahdiwafy.keyvault.provider.bitwarden.ServerEnv
import com.mahdiwafy.keyvault.provider.bitwarden.api.builder.buildIdentityUrl
import com.mahdiwafy.keyvault.res.*
import kotlinx.coroutines.flow.combine

internal class LoginCredentials(
    val email: String,
    val password: String,
    val clientSecret: String?,
)

internal class IdentityCredentials(
    val email: Validated<String>,
    val password: Validated<String>,
    val clientSecret: Validated<String>?,
    val emailCell: TextCell,
    val passwordCell: TextCell,
    val clientSecretCell: TextCell?,
)

internal class LoginCredentialsForm(
    private val scope: RememberStateFlowScope,
    args: BitwardenLoginRoute.Args,
) {
    val email = scope.textFieldHandle("login.email", args.email.orEmpty())
    val password = scope.textFieldHandle(PASSWORD, args.password.orEmpty())
    val clientSecret = scope.textFieldHandle("login.client_secret", args.clientSecret.orEmpty())
    private val failed = scope.mutablePersistedFlow<IdentityRequestFingerprint?>(CHALLENGE) { null }
    val changes = combine(email.sink, password.sink, clientSecret.sink, failed) { _, _, _, _ -> Unit }

    fun requireClientSecret(
        input: LoginCredentials,
        env: ServerEnv,
    ) {
        val identity = env.buildIdentityUrl()
        if (failed.value?.let { it.identityUrl != identity } == true) clientSecret.setText("")
        failed.value = IdentityRequestFingerprint(input.email, input.password, env.baseUrl, identity)
    }

    /** A challenge belongs to the credentials and the effective identity endpoint that issued it. */
    private fun requiredSecret(
        email: String,
        password: String,
        env: ServerEnv?,
    ): TextCell? {
        val request = failed.value ?: return null
        val server = ServerEnv(baseUrl = request.baseUrl, identityUrl = request.identityUrl)
        val matches = email == request.email && password == request.password &&
            env?.buildIdentityUrl() == server.buildIdentityUrl()
        return clientSecret.sink.value.takeIf { matches }
    }

    suspend fun validate(env: ServerEnv?): IdentityCredentials {
        val user = email.sink.value
        val pass = password.sink.value
        val secret = requiredSecret(user.text.trim(), pass.text, env)
        return IdentityCredentials(
            email = scope.validatedEmail(user.text),
            password = scope.validatedPassword(pass.text),
            clientSecret = secret?.let {
                if (it.text.isBlank()) {
                    Validated.Failure(it.text, scope.translate(Res.string.error_must_not_be_blank))
                } else {
                    Validated.Success(it.text)
                }
            },
            emailCell = user,
            passwordCell = pass,
            clientSecretCell = secret,
        )
    }

    fun captureEmail() = email.sink.value.text.trim().takeIf { validateEmail(it) == ValidationEmail.OK }

    fun capture(env: ServerEnv): LoginCredentials? {
        val user = captureEmail() ?: return null
        val pass = password.sink.value.text
        val secret = requiredSecret(user, pass, env)?.text
        return if (validatePassword(pass) == ValidationPassword.OK && secret?.isBlank() != true) {
            LoginCredentials(user, pass, secret)
        } else {
            null
        }
    }

    companion object {
        const val PASSWORD = "login.password"
        const val CHALLENGE = "login.failed_identity_request_fingerprint"
    }
}
