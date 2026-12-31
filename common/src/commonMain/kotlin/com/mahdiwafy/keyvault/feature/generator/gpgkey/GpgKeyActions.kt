package com.mahdiwafy.keyvault.feature.generator.gpgkey

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Save
import com.mahdiwafy.keyvault.common.io.effectTap
import com.mahdiwafy.keyvault.common.io.launchIn
import com.mahdiwafy.keyvault.common.model.GeneratedGpgKey
import com.mahdiwafy.keyvault.common.model.ToastMessage
import com.mahdiwafy.keyvault.common.usecase.CopyText
import com.mahdiwafy.keyvault.common.usecase.GpgKeyExport
import com.mahdiwafy.keyvault.common.usecase.GpgKeyPrivateExport
import com.mahdiwafy.keyvault.common.usecase.GpgKeyPublicExport
import com.mahdiwafy.keyvault.feature.localization.wrap
import com.mahdiwafy.keyvault.feature.navigation.NavigationIntent
import com.mahdiwafy.keyvault.feature.navigation.state.RememberStateFlowScope
import com.mahdiwafy.keyvault.res.Res
import com.mahdiwafy.keyvault.res.*
import com.mahdiwafy.keyvault.ui.ContextItemBuilder
import com.mahdiwafy.keyvault.ui.FlatItemAction
import com.mahdiwafy.keyvault.ui.icons.icon
import org.jetbrains.compose.resources.StringResource

object GpgKeyActions {
    context(stateScope: RememberStateFlowScope, contextItemBuilder: ContextItemBuilder)
    fun addAll(
        gpgKey: GeneratedGpgKey,
        gpgKeyExport: GpgKeyExport,
        publicKeyExport: GpgKeyPublicExport,
        privateKeyExport: GpgKeyPrivateExport,
        copyItemFactory: CopyText,
    ) = with(stateScope) {
        with(contextItemBuilder) {
            section {
                this += copyItemFactory.FlatItemAction(
                    id = "gpgKey.copyPublicKey",
                    title = Res.string.copy_public_key.wrap(),
                    value = gpgKey.publicKeyArmored,
                    type = CopyText.Type.PUBLIC_KEY,
                )
                this += copyItemFactory.FlatItemAction(
                    id = "gpgKey.copyFingerprint",
                    title = Res.string.copy_fingerprint.wrap(),
                    value = gpgKey.fingerprint,
                    type = CopyText.Type.FINGERPRINT,
                )
                this += copyItemFactory.FlatItemAction(
                    id = "gpgKey.copyPrivateKey",
                    title = Res.string.copy_unencrypted_private_key.wrap(),
                    value = gpgKey.privateKeyArmored,
                    type = CopyText.Type.PRIVATE_KEY,
                    hidden = true,
                )
            }
            section {
                this += savePublicKey(
                    request = GpgKeyPublicExport.Request(
                        fingerprint = gpgKey.fingerprint,
                        publicKeyArmored = gpgKey.publicKeyArmored,
                    ),
                    publicKeyExport = publicKeyExport,
                )
                this += savePrivateKey(
                    request = GpgKeyPrivateExport.Request(
                        fingerprint = gpgKey.fingerprint,
                        privateKeyArmored = gpgKey.privateKeyArmored,
                    ),
                    privateKeyExport = privateKeyExport,
                )
                this += saveKeys(
                    request = GpgKeyExport.Request(
                        fingerprint = gpgKey.fingerprint,
                        publicKeyArmored = gpgKey.publicKeyArmored,
                        privateKeyArmored = gpgKey.privateKeyArmored,
                    ),
                    gpgKeyExport = gpgKeyExport,
                )
            }
        }
    }

    context(stateScope: RememberStateFlowScope)
    fun savePublicKey(
        request: GpgKeyPublicExport.Request,
        publicKeyExport: GpgKeyPublicExport,
    ): FlatItemAction = with(stateScope) {
        FlatItemAction(
            id = "gpgKey.savePublicKey",
            leading = icon(Icons.Outlined.Save),
            title = Res.string.key_action_save_public_key_title.wrap(),
            onClick = {
                publicKeyExport(request)
                    .effectTap { uri ->
                        sendSuccessMessage(
                            title = Res.string.key_action_save_public_key_saved_downloads_success_title,
                            uri = uri,
                        )
                    }
                    .launchIn(appScope)
            },
        )
    }

    context(stateScope: RememberStateFlowScope)
    fun savePrivateKey(
        request: GpgKeyPrivateExport.Request,
        privateKeyExport: GpgKeyPrivateExport,
    ): FlatItemAction = with(stateScope) {
        FlatItemAction(
            id = "gpgKey.savePrivateKey",
            leading = icon(Icons.Outlined.Save),
            title = Res.string.key_action_save_unencrypted_private_key_title.wrap(),
            onClick = {
                privateKeyExport(request)
                    .effectTap { uri ->
                        sendSuccessMessage(
                            title = Res.string.key_action_save_unencrypted_private_key_saved_downloads_success_title,
                            uri = uri,
                        )
                    }
                    .launchIn(appScope)
            },
        )
    }

    context(stateScope: RememberStateFlowScope)
    fun saveKeys(
        request: GpgKeyExport.Request,
        gpgKeyExport: GpgKeyExport,
    ): FlatItemAction = with(stateScope) {
        FlatItemAction(
            id = "gpgKey.saveKeys",
            leading = icon(Icons.Outlined.Save),
            title = Res.string.key_action_save_unencrypted_keys_title.wrap(),
            onClick = {
                gpgKeyExport(request)
                    .effectTap { uri ->
                        sendSuccessMessage(
                            title = Res.string.key_action_save_unencrypted_keys_saved_downloads_success_title,
                            uri = uri,
                        )
                    }
                    .launchIn(appScope)
            },
        )
    }

    context(stateScope: RememberStateFlowScope)
    private suspend fun sendSuccessMessage(
        title: StringResource,
        uri: String? = null,
    ) = with(stateScope) {
        val action = uri?.let { u ->
            ToastMessage.Action(
                title = translate(Res.string.file_action_reveal_title),
                onClick = {
                    val intent = NavigationIntent.NavigateToPreviewInFileManager(
                        uri = u,
                    )
                    navigate(intent)
                },
            )
        }
        message(
            ToastMessage(
                title = translate(title),
                type = ToastMessage.Type.SUCCESS,
                action = action,
            ),
        )
    }
}
