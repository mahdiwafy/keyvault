package com.mahdiwafy.keyvault.provider.bitwarden.usecase

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.io.flatten
import com.mahdiwafy.keyvault.common.io.ioEffect
import com.mahdiwafy.keyvault.common.io.map
import com.mahdiwafy.keyvault.common.model.PutProfileHiddenRequest
import com.mahdiwafy.keyvault.common.usecase.PutProfileHidden
import com.mahdiwafy.keyvault.core.store.bitwarden.BitwardenProfile
import com.mahdiwafy.keyvault.core.store.bitwarden.hidden
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.util.ModifyProfileById

/**
 * @author Wafy
 */
class PutProfileHiddenImpl(
    private val modifyProfileById: ModifyProfileById,
) : PutProfileHidden {
    override fun invoke(
        request: PutProfileHiddenRequest,
    ): IO<Boolean> = ioEffect {
        val profileIds = request.patch.keys
        modifyProfileById(
            profileIds,
        ) { model ->
            var new = model
            val hidden = request.patch[model.profileId]
                ?: return@modifyProfileById new
            new = new.copy(
                data_ = BitwardenProfile.hidden.set(new.data_, hidden),
            )
            new
        }
            // Report that we have actually modified the
            // profiles.
            .map { changedCipherIds ->
                true
            }
    }
        .flatten()
}
