package com.mahdiwafy.keyvault.provider.bitwarden.usecase

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.io.map
import com.mahdiwafy.keyvault.common.usecase.FavouriteCipherById
import com.mahdiwafy.keyvault.core.store.bitwarden.BitwardenCipher
import com.mahdiwafy.keyvault.core.store.bitwarden.favorite
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.util.ModifyCipherById
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.util.CipherPart
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.util.CipherParts

/**
 * @author Wafy
 */
class FavouriteCipherByIdImpl(
    private val modifyCipherById: ModifyCipherById,
) : FavouriteCipherById {
    companion object {
        private const val TAG = "FavouriteCipherById.bitwarden"
    }

    override fun invoke(
        cipherIds: Set<String>,
        favourite: Boolean,
    ): IO<Unit> = modifyCipherById(
        cipherIds,
        parts = CipherParts.Of(CipherPart.Favorite),
    ) { model ->
        var new = model
        new = new.copy(
            data_ = BitwardenCipher.favorite.set(new.data_, favourite),
        )
        new
    }.map { Unit }
}
