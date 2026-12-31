package com.mahdiwafy.keyvault.provider.bitwarden.usecase

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.io.map
import com.mahdiwafy.keyvault.common.usecase.UnarchiveCipherById
import com.mahdiwafy.keyvault.core.store.bitwarden.BitwardenCipher
import com.mahdiwafy.keyvault.core.store.bitwarden.archivedDate
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.util.ModifyCipherById
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.util.CipherPart
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.util.CipherParts

/**
 * @author Wafy
 */
class UnarchiveCipherByIdImpl(
    private val modifyCipherById: ModifyCipherById,
) : UnarchiveCipherById {
    companion object {
        private const val TAG = "UnarchiveCipherById.bitwarden"
    }

    override fun invoke(
        cipherIds: Set<String>,
    ): IO<Unit> = performUnarchiveCipher(
        cipherIds = cipherIds,
    ).map { Unit }

    private fun performUnarchiveCipher(
        cipherIds: Set<String>,
    ) = modifyCipherById(
        cipherIds,
        parts = CipherParts.Of(CipherPart.ArchivedDate),
    ) { model ->
        var new = model
        // Un-archive the model.
        new = model.copy(
            data_ = BitwardenCipher.archivedDate.set(new.data_, null),
        )
        new
    }
}
