package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.io.ioEffect
import com.mahdiwafy.keyvault.common.service.agent.isEligibleForAgent
import com.mahdiwafy.keyvault.common.service.crypto.GpgOpenPgpPrivateKey
import com.mahdiwafy.keyvault.common.service.gpgagent.toGpgOpenPgpSecretOrNull
import com.mahdiwafy.keyvault.common.service.gpgagent.toGpgDecryptionKeyOrNull
import com.mahdiwafy.keyvault.common.usecase.GetCiphers
import com.mahdiwafy.keyvault.common.usecase.GetGpgDecryptionKeys
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first

class GetGpgDecryptionKeysImpl(
    private val getCiphers: GetCiphers,
) : GetGpgDecryptionKeys {
    override fun invoke(): IO<List<GpgOpenPgpPrivateKey>> = ioEffect(Dispatchers.Default) {
        getCiphers()
            .first()
            .asSequence()
            .filter { it.isEligibleForAgent() }
            .mapNotNull { it.toGpgOpenPgpSecretOrNull()?.toGpgDecryptionKeyOrNull() }
            // A key saved twice would be tried twice on every entry it
            // does not decrypt.
            .distinct()
            .toList()
    }
}
