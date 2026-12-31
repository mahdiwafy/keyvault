package com.mahdiwafy.keyvault.provider.bitwarden.repository

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.core.store.bitwarden.BitwardenCipher

interface BitwardenCipherRepository : BaseRepository<BitwardenCipher> {
    fun getById(id: String): IO<BitwardenCipher?>
}
