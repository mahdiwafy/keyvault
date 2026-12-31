package com.mahdiwafy.keyvault.provider.bitwarden.usecase

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.io.map
import com.mahdiwafy.keyvault.common.usecase.ArchiveCipherById
import com.mahdiwafy.keyvault.core.store.bitwarden.BitwardenCipher
import com.mahdiwafy.keyvault.core.store.bitwarden.archivedDate
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.util.ModifyCipherById
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.util.CipherPart
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.util.CipherParts
import kotlin.time.Clock

/**
 * @author Wafy
 */
class ArchiveCipherByIdImpl(
    private val modifyCipherById: ModifyCipherById,
) : ArchiveCipherById {
    override fun invoke(
        cipherIds: Set<String>,
    ): IO<Unit> = performArchiveCipher(
        cipherIds = cipherIds,
    ).map { Unit }

    private fun performArchiveCipher(
        cipherIds: Set<String>,
    ) = modifyCipherById(
        cipherIds,
        parts = CipherParts.Of(CipherPart.ArchivedDate),
    ) { model ->
        var new = model
        // Add the archived instant to mark the model as archived.
        val now = Clock.System.now()
        new = new.copy(
            data_ = BitwardenCipher.archivedDate.set(new.data_, now),
        )
        new
    }
}
