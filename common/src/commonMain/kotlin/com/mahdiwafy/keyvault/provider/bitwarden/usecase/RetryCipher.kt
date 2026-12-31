package com.mahdiwafy.keyvault.provider.bitwarden.usecase

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.io.map
import com.mahdiwafy.keyvault.common.usecase.RetryCipher
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.util.ModifyCipherById
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.util.CipherParts

/**
 * @author Wafy
 */
class RetryCipherImpl(
    private val modifyCipherById: ModifyCipherById,
) : RetryCipher {
    companion object {
        private const val TAG = "RetryCipher.bitwarden"
    }

    override fun invoke(
        cipherIds: Set<String>,
    ): IO<Unit> = modifyCipherById(
        cipherIds = cipherIds,
        // A native row has nothing to send again.
        parts = CipherParts.None,
        checkIfChanged = false,
    ) { model ->
        model // change nothing
    }.map { Unit }
}
