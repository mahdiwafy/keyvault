package com.mahdiwafy.keyvault.provider.bitwarden.usecase

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.io.map
import com.mahdiwafy.keyvault.common.usecase.TrashCipherById
import com.mahdiwafy.keyvault.core.store.bitwarden.BitwardenCipher
import com.mahdiwafy.keyvault.core.store.bitwarden.deletedDate
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.util.ModifyCipherById
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.util.CipherPart
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.util.CipherParts
import kotlin.time.Clock

/**
 * @author Wafy
 */
class TrashCipherByIdImpl(
    private val modifyCipherById: ModifyCipherById,
) : TrashCipherById {
    companion object {
        private const val TAG = "TrashCipherById.bitwarden"
    }

    override fun invoke(
        cipherIds: Set<String>,
    ): IO<Unit> = performTrashCipher(
        cipherIds = cipherIds,
    ).map { Unit }

    private fun performTrashCipher(
        cipherIds: Set<String>,
    ) = modifyCipherById(
        cipherIds,
        parts = CipherParts.Of(CipherPart.DeletedDate),
        // Bitwarden does not update revision date of a
        // trashed cipher.
        updateRevisionDate = false,
    ) { model ->
        var new = model
        // Add the deleted instant to mark the model as trashed.
        // This does not actually remove the cipher, it
        // only puts it in the bin.
        val now = Clock.System.now()
        new = new.copy(
            data_ = BitwardenCipher.deletedDate.set(new.data_, now),
        )
        new
    }
}
