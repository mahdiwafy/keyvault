package com.mahdiwafy.keyvault.feature.generator.sshkey

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Save
import com.mahdiwafy.keyvault.common.io.effectTap
import com.mahdiwafy.keyvault.common.io.launchIn
import com.mahdiwafy.keyvault.common.model.KeyPair
import com.mahdiwafy.keyvault.common.model.ToastMessage
import com.mahdiwafy.keyvault.common.usecase.KeyCertificateExport
import com.mahdiwafy.keyvault.common.usecase.KeyPairExport
import com.mahdiwafy.keyvault.common.usecase.KeyPrivateExport
import com.mahdiwafy.keyvault.common.usecase.KeyPublicExport
import com.mahdiwafy.keyvault.common.usecase.CopyText
import com.mahdiwafy.keyvault.feature.navigation.state.RememberStateFlowScope
import com.mahdiwafy.keyvault.feature.localization.wrap
import com.mahdiwafy.keyvault.feature.navigation.NavigationIntent
import com.mahdiwafy.keyvault.res.Res
import com.mahdiwafy.keyvault.res.*
import com.mahdiwafy.keyvault.ui.ContextItemBuilder
import com.mahdiwafy.keyvault.ui.FlatItemAction
import com.mahdiwafy.keyvault.ui.icons.icon
import org.jetbrains.compose.resources.StringResource

object SshKeyActions {
    context(stateScope: RememberStateFlowScope, contextItemBuilder: ContextItemBuilder)
    fun addAll(
        keyPair: KeyPair,
        keyPairExport: KeyPairExport,
        publicKeyExport: KeyPublicExport,
        privateKeyExport: KeyPrivateExport,
        copyItemFactory: CopyText,
    ) = with(stateScope) {
        with(contextItemBuilder) {
            section {
                this += copyItemFactory.FlatItemAction(
                    id = "sshKey.copyPublicKey",
                    title = Res.string.copy_public_key.wrap(),
                    value = keyPair.publicKey.ssh,
                    type = CopyText.Type.PUBLIC_KEY,
                )
                this += copyItemFactory.FlatItemAction(
                    id = "sshKey.copyFingerprint",
                    title = Res.string.copy_fingerprint.wrap(),
                    value = keyPair.publicKey.fingerprint,
                    type = CopyText.Type.FINGERPRINT,
                )
                this += copyItemFactory.FlatItemAction(
                    id = "sshKey.copyPrivateKey",
                    title = Res.string.copy_unencrypted_private_key.wrap(),
                    value = keyPair.privateKey.ssh,
                    type = CopyText.Type.PRIVATE_KEY,
                    hidden = true,
                )
            }
            section {
                this += savePublicKey(
                    keyPair = keyPair,
                    publicKeyExport = publicKeyExport,
                )
                this += savePrivateKey(
                    keyPair = keyPair,
                    privateKeyExport = privateKeyExport,
                )
                this += FlatItemAction(
                    id = "sshKey.saveKeyPair",
                    leading = icon(Icons.Outlined.Save),
                    title = Res.string.key_action_save_unencrypted_keys_title.wrap(),
                    onClick = {
                        keyPairExport(keyPair)
                            .effectTap { uri ->
                                val title =
                                    Res.string.key_action_save_unencrypted_keys_saved_downloads_success_title
                                sendSuccessMessage(
                                    title = title,
                                    uri = uri,
                                )
                            }
                            .launchIn(appScope)
                    },
                )
            }
        }
    }

    context(stateScope: RememberStateFlowScope)
    fun savePublicKey(
        keyPair: KeyPair,
        publicKeyExport: KeyPublicExport,
    ): FlatItemAction = with(stateScope) {
        FlatItemAction(
            id = "sshKey.savePublicKey",
            leading = icon(Icons.Outlined.Save),
            title = Res.string.key_action_save_public_key_title.wrap(),
            onClick = {
                publicKeyExport(keyPair.publicKey)
                    .effectTap { uri ->
                        val title =
                            Res.string.key_action_save_public_key_saved_downloads_success_title
                        sendSuccessMessage(
                            title = title,
                            uri = uri,
                        )
                    }
                    .launchIn(appScope)
            },
        )
    }

    context(stateScope: RememberStateFlowScope)
    fun saveCertificate(
        certificate: String,
        certificateExport: KeyCertificateExport,
    ): FlatItemAction = with(stateScope) {
        FlatItemAction(
            id = "sshKey.saveCertificate",
            leading = icon(Icons.Outlined.Save),
            title = Res.string.key_action_save_certificate_title.wrap(),
            onClick = {
                certificateExport(certificate)
                    .effectTap { uri ->
                        val title =
                            Res.string.key_action_save_certificate_saved_downloads_success_title
                        sendSuccessMessage(
                            title = title,
                            uri = uri,
                        )
                    }
                    .launchIn(appScope)
            },
        )
    }

    context(stateScope: RememberStateFlowScope)
    fun savePrivateKey(
        keyPair: KeyPair,
        privateKeyExport: KeyPrivateExport,
    ): FlatItemAction = with(stateScope) {
        FlatItemAction(
            id = "sshKey.savePrivateKey",
            leading = icon(Icons.Outlined.Save),
            title = Res.string.key_action_save_unencrypted_private_key_title.wrap(),
            onClick = {
                privateKeyExport(keyPair.privateKey)
                    .effectTap { uri ->
                        val title =
                            Res.string.key_action_save_unencrypted_private_key_saved_downloads_success_title
                        sendSuccessMessage(
                            title = title,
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

        val msg = ToastMessage(
            title = translate(title),
            type = ToastMessage.Type.SUCCESS,
            action = action,
        )
        message(msg)
    }
}
