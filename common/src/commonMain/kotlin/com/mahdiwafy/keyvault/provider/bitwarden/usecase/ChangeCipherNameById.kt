package com.mahdiwafy.keyvault.provider.bitwarden.usecase

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.io.map
import com.mahdiwafy.keyvault.common.usecase.ChangeCipherNameById
import com.mahdiwafy.keyvault.core.store.bitwarden.BitwardenCipher
import com.mahdiwafy.keyvault.core.store.bitwarden.name
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.util.ModifyCipherById
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.util.CipherPart
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.util.CipherParts

/**
 * @author Wafy
 */
class ChangeCipherNameByIdImpl(
    private val modifyCipherById: ModifyCipherById,
) : ChangeCipherNameById {
    companion object {
        private const val TAG = "ChangeCipherNameById.bitwarden"
    }

    override fun invoke(
        cipherIdsToNames: Map<String, String>,
    ): IO<Unit> = withReads(cipherIdsToNames, reads = emptyMap())

    // The dialog was opened on the item: it gives the revision it read.
    override fun withReads(
        cipherIdsToNames: Map<String, String>,
        reads: Map<String, Long>,
    ): IO<Unit> = modifyCipherById(
        cipherIdsToNames
            .keys,
        parts = CipherParts.Of(CipherPart.Name),
        reads = reads,
    ) { model ->
        val name = cipherIdsToNames.getValue(model.cipherId)
        var new = model
        new = new.copy(
            data_ = BitwardenCipher.name.set(new.data_, name),
        )
        new
    }.map { Unit }
}
