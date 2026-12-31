package com.mahdiwafy.keyvault.provider.bitwarden.usecase

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.io.map
import com.mahdiwafy.keyvault.common.usecase.CipherRemovePasswordHistory
import com.mahdiwafy.keyvault.core.store.bitwarden.BitwardenCipher
import com.mahdiwafy.keyvault.core.store.bitwarden.passwordHistory
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.util.ModifyCipherById
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.util.CipherPart
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.util.CipherParts

/**
 * @author Wafy
 */
class CipherRemovePasswordHistoryImpl(
    private val modifyCipherById: ModifyCipherById,
) : CipherRemovePasswordHistory {
    companion object {
        private const val TAG = "CipherRemovePasswordHistory.bitwarden"
    }

    override fun invoke(
        cipherId: String,
    ): IO<Unit> = modifyCipherById(
        setOf(cipherId),
        parts = CipherParts.Of(
            parts = emptySet(),
            emptied = setOf(CipherPart.PasswordHistory),
        ),
    ) { model ->
        var new = model
        new = new.copy(
            data_ = BitwardenCipher.passwordHistory
                .set(new.data_, emptyList()),
        )
        new
    }.map { Unit }
}
