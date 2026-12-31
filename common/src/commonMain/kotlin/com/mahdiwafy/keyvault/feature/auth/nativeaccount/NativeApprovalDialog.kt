package com.mahdiwafy.keyvault.feature.auth.nativeaccount

import androidx.compose.runtime.Composable
import arrow.core.Either
import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.io.attempt
import com.mahdiwafy.keyvault.common.io.bind
import com.mahdiwafy.keyvault.common.io.runCatchingUnlessCancelled
import com.mahdiwafy.keyvault.common.model.ToastMessage
import com.mahdiwafy.keyvault.core.store.bitwarden.NativeAccountToken.Secret
import com.mahdiwafy.keyvault.feature.confirmation.ConfirmationResult
import com.mahdiwafy.keyvault.feature.confirmation.ConfirmationRoute
import com.mahdiwafy.keyvault.feature.confirmation.ConfirmationRouteFactory
import com.mahdiwafy.keyvault.feature.confirmation.awaitConfirmation
import com.mahdiwafy.keyvault.feature.navigation.state.RememberStateFlowScope
import com.mahdiwafy.keyvault.provider.nativeaccount.host.NativeHostAnswer
import com.mahdiwafy.keyvault.provider.nativeaccount.keys.NativeApproval
import com.mahdiwafy.keyvault.provider.nativeaccount.keys.NativeApprovalStoreManager
import com.mahdiwafy.keyvault.provider.nativeaccount.keys.NativePromptResult
import com.mahdiwafy.keyvault.provider.nativeaccount.keys.NativeSigningAction
import com.mahdiwafy.keyvault.res.Res
import com.mahdiwafy.keyvault.res.error_incorrect_password
import com.mahdiwafy.keyvault.res.native_access_change_action
import com.mahdiwafy.keyvault.res.native_approve_unavailable
import com.mahdiwafy.keyvault.res.native_password_finishing
import com.mahdiwafy.keyvault.res.native_password_repair
import com.mahdiwafy.keyvault.res.native_revoke_title
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext

/**
 * Ends the change that runs where its screen has closed: its next dialog would show over another
 * screen. A screen closes in one go on the main thread, and its dialogs, closed before it, answer
 * from there: so this looks from there too.
 */
internal suspend fun RememberStateFlowScope.ensureScreenOpen() = withContext(Dispatchers.Main) {
    screenScope.ensureActive()
}

/** Request one approval for the already reviewed action. No form values travel through this dialog. */
@Suppress("LongParameterList", "ReturnCount")
internal suspend fun RememberStateFlowScope.requestNativeApproval(
    accountId: String,
    manager: NativeApprovalStoreManager?,
    factory: ConfirmationRouteFactory,
    title: String,
    action: NativeSigningAction,
    icon: @Composable () -> Unit,
    subtitle: String? = null,
    passwordError: String? = null,
): NativeApproval? {
    val state = manager?.status(accountId)
    if (blockedByProtection(state)) return null
    var message: String? = null
    val allowDevice = action !is NativeSigningAction.Rename && passwordError == null
    if (allowDevice && state?.enabled == true && manager.available) {
        val result = runCatchingUnlessCancelled {
            manager.authorize(accountId, context, title, action, subtitle)
        }.getOrElse {
            message = translate(Res.string.native_approve_unavailable)
            NativePromptResult.UsePassword
        }
        when (result) {
            is NativePromptResult.Approved -> return result.value
            NativePromptResult.Cancelled -> return null
            NativePromptResult.UsePassword -> Unit
        }
    }

    val args = ConfirmationRoute.Args(
        title = title,
        icon = icon,
        subtitle = subtitle,
        message = message,
        items = listOf(nativeHostPasswordItem().copy(initialError = passwordError)),
    )
    val dialog = nativeActionDialog(action, args)
    val result = awaitConfirmation(factory, dialog) as? ConfirmationResult.Confirm ?: return null
    return (result.data[NATIVE_HOST_PASSWORD_KEY] as? String)?.let(NativeApproval::Password)
}

/** Keep both names in the scrollable body of the review and password dialogs, above the form. */
internal suspend fun RememberStateFlowScope.nativeActionDialog(
    action: NativeSigningAction,
    args: ConfirmationRoute.Args,
): ConfirmationRoute.Args = when (action) {
    is NativeSigningAction.Rename -> args.copy(subtitle = null, message = args.subtitle)

    is NativeSigningAction.Access -> {
        val title = if (action.change.level == null) {
            Res.string.native_revoke_title
        } else {
            Res.string.native_access_change_action
        }
        args.copy(
            title = translate(title),
            message = listOfNotNull(args.title, args.message).joinToString("\n\n"),
        )
    }

    else -> args
}

private suspend fun RememberStateFlowScope.blockedByProtection(state: NativeApprovalStoreManager.Status?): Boolean {
    val blocked = when {
        state?.pending == true -> Res.string.native_password_finishing
        state != null && Secret.SigningSeed in state.repair -> Res.string.native_password_repair
        else -> return false
    }
    message(ToastMessage(type = ToastMessage.Type.ERROR, title = translate(blocked)))
    return true
}

/** Retry only the password step, keeping the same reviewed action and plan. */
@Suppress("LongParameterList")
internal suspend fun RememberStateFlowScope.runNativeChange(
    accountId: String,
    manager: NativeApprovalStoreManager?,
    factory: ConfirmationRouteFactory,
    title: String,
    action: NativeSigningAction,
    icon: @Composable () -> Unit,
    subtitle: String? = null,
    run: (NativeApproval) -> IO<NativeHostAnswer>,
): Either<Throwable, NativeHostAnswer>? {
    var error: String? = null
    while (true) {
        ensureScreenOpen()
        val approval = requestNativeApproval(
            accountId,
            manager,
            factory,
            title,
            action,
            icon,
            subtitle,
            passwordError = error,
        ) ?: return null
        val answer = run(approval).attempt().bind()
        if (answer.getOrNull() != NativeHostAnswer.WrongPassword) return answer
        error = translate(Res.string.error_incorrect_password)
    }
}
