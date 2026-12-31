package com.mahdiwafy.keyvault.provider.bitwarden.usecase

import arrow.core.getOrElse
import com.mahdiwafy.keyvault.common.io.map
import com.mahdiwafy.keyvault.common.model.PatchSendRequest
import com.mahdiwafy.keyvault.common.service.text.Base64Service
import com.mahdiwafy.keyvault.common.usecase.PatchSendById
import com.mahdiwafy.keyvault.core.store.bitwarden.BitwardenOptionalStringNullable
import com.mahdiwafy.keyvault.core.store.bitwarden.BitwardenSend
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.util.ModifySendById

/**
 * @author Wafy
 */
class PatchSendByIdImpl(
    private val modifySendById: ModifySendById,
    private val base64Service: Base64Service,
) : PatchSendById {
    companion object {
        private const val TAG = "PatchSendById.bitwarden"
    }

    override fun invoke(
        patch: PatchSendRequest,
    ) = performPatchSend(
        patch = patch,
    ).map { true }

    private fun performPatchSend(
        patch: PatchSendRequest,
    ) = modifySendById(
        sendIds = patch.patch.keys,
    ) { model ->
        // KeyVault shows item sends, but does not change them. An
        // unchanged send is not written.
        if (model.data_.type == BitwardenSend.Type.Item) {
            return@modifySendById model
        }
        val p = patch.patch.getValue(model.sendId)

        val data = model.data_
            .run {
                val passwordBase64 = p.password
                    .map { newPassword ->
                        val newPasswordBase64 = newPassword
                            ?.let(base64Service::encodeToString)
                        newPasswordBase64.let(BitwardenOptionalStringNullable::Some)
                    }
                    .getOrElse { changes?.passwordBase64 ?: BitwardenOptionalStringNullable.None }
                copy(
                    name = p.name.getOrElse { name },
                    hideEmail = p.hideEmail.getOrElse { hideEmail },
                    disabled = p.disabled.getOrElse { disabled },
                    file = p.fileName
                        .map { fileName ->
                            file?.copy(
                                fileName = fileName,
                            )
                        }
                        .getOrElse { file },
                    changes = (changes ?: BitwardenSend.Changes()).copy(
                        passwordBase64 = passwordBase64,
                    ),
                )
            }
        model.copy(data_ = data)
    }
}
