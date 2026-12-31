package com.mahdiwafy.keyvault.feature.changepassword

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.io.attempt
import com.mahdiwafy.keyvault.common.io.effectTap
import com.mahdiwafy.keyvault.common.io.finally
import com.mahdiwafy.keyvault.common.io.handleErrorTap
import com.mahdiwafy.keyvault.common.io.launchIn
import com.mahdiwafy.keyvault.common.model.ToastMessage
import com.mahdiwafy.keyvault.common.model.VaultState
import com.mahdiwafy.keyvault.common.usecase.WindowCoroutineScope
import com.mahdiwafy.keyvault.feature.navigation.state.RememberStateFlowScope
import com.mahdiwafy.keyvault.feature.navigation.state.navigatePopSelf
import com.mahdiwafy.keyvault.res.*
import com.mahdiwafy.keyvault.res.Res
import kotlinx.coroutines.flow.MutableStateFlow
import org.jetbrains.compose.resources.StringResource

/**
 * Changes the app password or the key derivation of the vault, see
 * [VaultState.Main.ChangePassword.WithPassword.getCreateIo] for the arguments.
 */
internal typealias ChangePasswordAction = (
    currentPassword: String,
    change: VaultState.Main.ChangePassword.Change,
) -> Unit

/**
 * Creates the action that changes the app password or the key derivation
 * of the [state]. A change runs one at a time, see [launchChangePassword].
 *
 * @param successMessage the toast to show once the change completes.
 */
internal fun RememberStateFlowScope.createChangePasswordAction(
    state: VaultState.Main,
    windowCoroutineScope: WindowCoroutineScope,
    loadingSink: MutableStateFlow<Boolean>,
    successMessage: StringResource = Res.string.changepassword_password_changed_successfully,
): ChangePasswordAction = { currentPassword, change ->
    launchChangePassword(
        io = state.changePassword.withMasterPassword
            .getCreateIo(currentPassword, change),
        windowCoroutineScope = windowCoroutineScope,
        loadingSink = loadingSink,
        successMessage = successMessage,
    )
}

/**
 * Runs the password change [io], unless one runs already: a second one is ignored. Shows
 * the [loadingSink] meanwhile. Once the password changes, closes the screen and tells what
 * the change did not carry over. A failure is shown as a message and keeps the screen.
 */
private fun RememberStateFlowScope.launchChangePassword(
    io: IO<VaultState.Main.ChangePassword.Report>,
    windowCoroutineScope: WindowCoroutineScope,
    loadingSink: MutableStateFlow<Boolean>,
    successMessage: StringResource,
) {
    if (!loadingSink.compareAndSet(expect = false, update = true)) {
        return
    }
    io
        .effectTap { report ->
            val msg = ToastMessage(
                title = translate(successMessage),
                type = ToastMessage.Type.SUCCESS,
            )
            message(msg)
            val notResealed = report.authoritiesNotResealed
            if (notResealed > 0) {
                val warning = ToastMessage(
                    title = translate(
                        Res.plurals.changepassword_authority_not_resealed_plural,
                        notResealed,
                        notResealed,
                    ),
                    type = ToastMessage.Type.ERROR,
                )
                message(warning)
            }
            val notRewrapped = report.nativeAccountsNotRewrapped
            if (report.nativeCleanupPending) {
                message(ToastMessage(title = translate(Res.string.native_password_finishing)))
            } else if (notRewrapped > 0) {
                val warning = ToastMessage(
                    title = translate(
                        Res.plurals.changepassword_native_accounts_need_attention_plural,
                        notRewrapped,
                        notRewrapped,
                        translate(Res.string.native_key_protection_title),
                    ),
                    type = ToastMessage.Type.ERROR,
                )
                message(warning)
            }
            // Pop the screen
            navigatePopSelf()
        }
        .handleErrorTap { e ->
            message(e)
        }
        .finally {
            loadingSink.value = false
        }
        .attempt()
        .launchIn(windowCoroutineScope)
}
