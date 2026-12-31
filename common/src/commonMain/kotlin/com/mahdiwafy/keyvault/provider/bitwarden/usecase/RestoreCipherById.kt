package com.mahdiwafy.keyvault.provider.bitwarden.usecase

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.io.map
import com.mahdiwafy.keyvault.common.usecase.RestoreCipherById
import com.mahdiwafy.keyvault.core.store.bitwarden.BitwardenCipher
import com.mahdiwafy.keyvault.core.store.bitwarden.deletedDate
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.util.ModifyCipherById
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.util.CipherPart
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.util.CipherParts

/**
 * @author Wafy
 */
class RestoreCipherByIdImpl(
    private val modifyCipherById: ModifyCipherById,
) : RestoreCipherById {
    companion object {
        private const val TAG = "RestoreCipherById.bitwarden"
    }

    override fun invoke(
        cipherIds: Set<String>,
    ): IO<Unit> = performRestoreCipher(
        cipherIds = cipherIds,
    ).map { Unit }

    private fun performRestoreCipher(
        cipherIds: Set<String>,
    ) = modifyCipherById(
        cipherIds,
        parts = CipherParts.Of(CipherPart.DeletedDate),
    ) { model ->
        var new = model
        // Un-trash the model.
        new = model.copy(
            data_ = BitwardenCipher.deletedDate.set(new.data_, null),
        )
        new
    }
}
