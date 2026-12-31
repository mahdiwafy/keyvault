package com.mahdiwafy.keyvault.feature.keyvault.setup

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.io.bind
import com.mahdiwafy.keyvault.common.io.handleErrorTap
import com.mahdiwafy.keyvault.common.io.ioEffect
import com.mahdiwafy.keyvault.common.io.ioRaise
import com.mahdiwafy.keyvault.common.model.AccountId
import com.mahdiwafy.keyvault.common.model.MasterKdf
import com.mahdiwafy.keyvault.common.model.VaultState
import com.mahdiwafy.keyvault.feature.auth.bitwarden.BitwardenLoginOverrides
import com.mahdiwafy.keyvault.feature.auth.bitwarden.BitwardenLoginRoute
import com.mahdiwafy.keyvault.feature.auth.bitwarden.BitwardenLoginScreen
import com.mahdiwafy.keyvault.feature.navigation.Route
import com.mahdiwafy.keyvault.feature.navigation.RouteResultTransmitter
import com.mahdiwafy.keyvault.provider.bitwarden.ServerEnv
import com.mahdiwafy.keyvault.provider.bitwarden.ServerTwoFactorToken
import com.mahdiwafy.keyvault.provider.bitwarden.transport.MutualTlsServiceNative
import com.mahdiwafy.keyvault.provider.bitwarden.transport.MutualTlsSystemStore
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.internal.AddAccount
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.internal.RequestEmailTfa
import org.koin.compose.currentKoinScope

/**
 * First run has no onboarding screen: a fresh install opens the real
 * Bitwarden/Vaultwarden login form directly. Accounts are stored encrypted
 * under the local vault master key, so the vault must exist before the
 * account can be saved; submitting the form creates it transparently with
 * the master password just entered, then the main screen continues into
 * the same login (prefilled, auto-submitted) to bind the account.
 */
data class FirstRunLoginRoute(
    val createVaultWithMasterPassword: VaultState.Create.WithPassword,
) : Route {
    @Composable
    override fun Content() {
        val scope = currentKoinScope()
        val overrides = remember(createVaultWithMasterPassword) {
            BitwardenLoginOverrides(
                addAccount = FirstRunAddAccount(createVaultWithMasterPassword),
                // Only reachable after a TwoFaRequired error, which the
                // first-run submit never produces: 2FA is handled by the
                // real login inside the vault.
                requestEmailTfa = object : RequestEmailTfa {
                    override fun invoke(env: ServerEnv, email: String, password: String): IO<Unit> =
                        ioRaise(IllegalStateException("Email 2FA is not available before the vault exists"))
                },
                mutualTlsService = MutualTlsServiceNative(
                    systemStore = scope.getOrNull<MutualTlsSystemStore>(),
                ),
            )
        }
        BitwardenLoginScreen(
            // Success is the vault-state switch to Main, not a route result.
            transmitter = object : RouteResultTransmitter<Unit> {
                override fun invoke(result: Unit) = Unit
            },
            args = BitwardenLoginRoute.Args(),
            overrides = overrides,
        )
    }
}

/**
 * Stands in for the session-scoped [AddAccount] before a vault exists:
 * stashes the entered sign-in for the main screen and creates the local
 * vault with the same master password. The account itself is bound by the
 * real login flow right after, inside the vault session.
 */
internal class FirstRunAddAccount(
    private val createVault: VaultState.Create.WithPassword,
) : AddAccount {
    override fun invoke(
        accountId: String?,
        env: ServerEnv,
        twoFactorToken: ServerTwoFactorToken?,
        clientSecret: String?,
        email: String,
        password: String,
    ): IO<AccountId> = ioEffect {
        // Stash before creating: the vault state can switch to Main (and
        // consume the pending login) as soon as creation lands.
        PendingFirstLogin.stash(
            BitwardenLoginRoute.Args(
                email = email,
                password = password,
                clientSecret = clientSecret,
                env = env,
                autoSubmit = true,
            ),
        )
        createVault.getCreateIo(password, MasterKdf.Argon2id.DEFAULT).bind()
        AccountId("first-run")
    }.handleErrorTap {
        PendingFirstLogin.clear()
    }
}
