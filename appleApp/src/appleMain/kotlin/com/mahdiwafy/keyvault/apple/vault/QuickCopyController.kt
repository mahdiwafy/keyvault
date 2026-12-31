package com.mahdiwafy.keyvault.apple.vault

import com.mahdiwafy.keyvault.apple.core.sessionKoin
import com.mahdiwafy.keyvault.common.io.bind
import com.mahdiwafy.keyvault.common.model.GeneratorContext
import com.mahdiwafy.keyvault.common.model.GetPasswordResult
import com.mahdiwafy.keyvault.common.model.PasswordGeneratorConfig
import com.mahdiwafy.keyvault.common.model.VaultState
import com.mahdiwafy.keyvault.common.service.clipboard.ClipboardService
import com.mahdiwafy.keyvault.common.usecase.GetCiphers
import com.mahdiwafy.keyvault.common.usecase.GetPassword
import com.mahdiwafy.keyvault.common.usecase.GetTotpCode
import com.mahdiwafy.keyvault.apple.core.CoreContext
import com.mahdiwafy.keyvault.feature.confirmation.elevatedaccess.ElevatedAccessResult
import com.mahdiwafy.keyvault.feature.confirmation.elevatedaccess.ElevatedAccessRoute
import com.mahdiwafy.keyvault.feature.navigation.NavigationIntent
import com.mahdiwafy.keyvault.feature.navigation.registerRouteResultReceiver
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.first
import org.koin.core.scope.Scope

internal class QuickCopyController(
    private val ctx: CoreContext,
) {
    var navigationInterceptorProvider: ((Scope) -> ((NavigationIntent) -> Boolean))? = null

    private val clipboardService: ClipboardService by lazy { ctx.koin.get() }
    private val getPassword: GetPassword by lazy { ctx.koin.get() }

    suspend fun quickCopyCipherField(secretId: String, accountId: String, field: String) {
        val state = ctx.currentState() as? VaultState.Main ?: return
        val getCiphers = state.sessionKoin.get<GetCiphers>()
        val secret = getCiphers().first()
            .firstOrNull { it.id == secretId && it.accountId == accountId }
            ?: return
        // Match cipher detail: public username and current OTP do not require
        // elevated access, but a protected password must never bypass it through
        // Recents, quick search, or the menu-bar popover.
        if (field == "password" && secret.reprompt && secret.login?.password != null) {
            val interceptor = navigationInterceptorProvider?.invoke(state.sessionKoin) ?: return
            var consumed = false
            val route = registerRouteResultReceiver(ElevatedAccessRoute()) { result ->
                if (!consumed) {
                    consumed = true
                    if (result is ElevatedAccessResult.Allow) {
                        ctx.scope.launch {
                            // Re-resolve after authentication: the vault could have
                            // locked, or the item could have changed while prompting.
                            if ((ctx.currentState() as? VaultState.Main)?.session !== state.session) return@launch
                            val current = getCiphers().first()
                                .firstOrNull { it.id == secretId && it.accountId == accountId }
                            if ((ctx.currentState() as? VaultState.Main)?.session !== state.session) return@launch
                            current?.login?.password?.let {
                                clipboardService.setPrimaryClip(it, concealed = true)
                            }
                        }
                    }
                }
            }
            ctx.publishOnMain { interceptor(NavigationIntent.NavigateToRoute(route)) }
            return
        }
        when (field) {
            "username" -> secret.login?.username
                ?.let { clipboardService.setPrimaryClip(it, concealed = false) }

            "password" -> secret.login?.password
                ?.let { clipboardService.setPrimaryClip(it, concealed = true) }

            "otp" -> {
                val token = secret.login?.totp?.token ?: return
                val getTotpCode = state.sessionKoin.get<GetTotpCode>()
                val code = getTotpCode(token).first().fold(ifLeft = { null }, ifRight = { it.code })
                    ?: return
                clipboardService.setPrimaryClip(code, concealed = false)
            }
        }
    }

    /** A fixed strong config; the full generator screen remains the place to customize options. */
    suspend fun generateAndCopyPassword() {
        val config = PasswordGeneratorConfig.Password(
            length = 16,
            uppercaseChars = ('A'..'Z').toList(),
            lowercaseChars = ('a'..'z').toList(),
            numberChars = ('0'..'9').toList(),
            symbolChars = "!@#\$%^&*".toList(),
            uppercaseMin = 1L,
            lowercaseMin = 1L,
            numbersMin = 1L,
            symbolsMin = 1L,
        )
        val result = getPassword(GeneratorContext(host = null), config).bind()
        val value = (result as? GetPasswordResult.Value)?.value ?: return
        clipboardService.setPrimaryClip(value, concealed = false)
    }
}
