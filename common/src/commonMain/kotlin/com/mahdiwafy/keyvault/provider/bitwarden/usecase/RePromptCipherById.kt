package com.mahdiwafy.keyvault.provider.bitwarden.usecase

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.io.map
import com.mahdiwafy.keyvault.common.usecase.RePromptCipherById
import com.mahdiwafy.keyvault.core.store.bitwarden.BitwardenCipher
import com.mahdiwafy.keyvault.core.store.bitwarden.reprompt
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.util.ModifyCipherById
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.util.CipherPart
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.util.CipherParts

/**
 * @author Wafy
 */
class RePromptCipherByIdImpl(
    private val modifyCipherById: ModifyCipherById,
) : RePromptCipherById {
    companion object {
        private const val TAG = "FavouriteCipherById.bitwarden"
    }

    override fun invoke(
        cipherIds: Set<String>,
        reprompt: Boolean,
    ): IO<Unit> = modifyCipherById(
        cipherIds,
        parts = CipherParts.Of(CipherPart.Reprompt),
    ) { model ->
        val type = if (reprompt) {
            BitwardenCipher.RepromptType.Password
        } else {
            BitwardenCipher.RepromptType.None
        }

        var new = model
        new = new.copy(
            data_ = BitwardenCipher.reprompt.set(new.data_, type),
        )
        new
    }.map { Unit }
}
