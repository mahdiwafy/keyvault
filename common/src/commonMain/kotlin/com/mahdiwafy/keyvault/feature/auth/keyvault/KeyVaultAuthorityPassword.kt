package com.mahdiwafy.keyvault.feature.auth.keyvault

import androidx.compose.runtime.Composable
import com.mahdiwafy.keyvault.common.io.bind
import com.mahdiwafy.keyvault.common.usecase.ConfirmAccessByPasswordUseCase
import com.mahdiwafy.keyvault.feature.confirmation.ConfirmationRoute
import com.mahdiwafy.keyvault.feature.confirmation.ConfirmationRouteFactory
import com.mahdiwafy.keyvault.feature.confirmation.awaitConfirmationDialog
import com.mahdiwafy.keyvault.feature.navigation.state.RememberStateFlowScope
import com.mahdiwafy.keyvault.provider.keyvault.KeyVaultPasswordPrompt
import com.mahdiwafy.keyvault.res.Res
import com.mahdiwafy.keyvault.res.app_link_authority_password_title
import com.mahdiwafy.keyvault.res.app_password
import com.mahdiwafy.keyvault.res.error_incorrect_password
import org.jetbrains.compose.resources.StringResource

/**
 * Asks for the app password to authorize the action named by [title]. Only the app password
 * opens the authority key of this device, see
 * [com.mahdiwafy.keyvault.provider.keyvault.KeyVaultAuthorityKeys]. Biometrics and other
 * unlock factors do not. Asks again after a wrong password; returns `null` if the user
 * cancels.
 */
suspend fun RememberStateFlowScope.awaitKeyVaultAuthorityPassword(
    confirmationRouteFactory: ConfirmationRouteFactory,
    confirmAccessByPassword: ConfirmAccessByPasswordUseCase,
    title: StringResource = Res.string.app_link_authority_password_title,
    icon: (@Composable () -> Unit)? = null,
): String? {
    var attempt = 0
    while (true) {
        val password = awaitConfirmationDialog(
            confirmationRouteFactory = confirmationRouteFactory,
            item = ConfirmationRoute.Args.Item.StringItem(
                key = "keyvault_authority_password:$attempt",
                title = translate(Res.string.app_password),
                type = ConfirmationRoute.Args.Item.StringItem.Type.Password,
                canBeEmpty = false,
                ephemeral = true,
                initialError = if (attempt > 0) translate(Res.string.error_incorrect_password) else null,
            ),
            icon = icon,
            title = translate(title),
        ) ?: return null
        if (confirmAccessByPassword(password).bind()) return password
        attempt++
    }
}

/** Returns the [KeyVaultPasswordPrompt] of the screen, see [awaitKeyVaultAuthorityPassword]. */
fun RememberStateFlowScope.keyvaultAuthorityPasswordPrompt(
    confirmationRouteFactory: ConfirmationRouteFactory,
    confirmAccessByPassword: ConfirmAccessByPasswordUseCase,
): KeyVaultPasswordPrompt = {
    awaitKeyVaultAuthorityPassword(
        confirmationRouteFactory = confirmationRouteFactory,
        confirmAccessByPassword = confirmAccessByPassword,
    )
}
