package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.model.MasterKdf
import com.mahdiwafy.keyvault.common.service.vault.FingerprintReadRepository
import com.mahdiwafy.keyvault.common.usecase.GetMasterKdf
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

class GetMasterKdfImpl(
    private val fingerprintReadRepository: FingerprintReadRepository,
) : GetMasterKdf {
    override fun invoke(): Flow<MasterKdf?> = fingerprintReadRepository
        .get()
        .map { fingerprint -> fingerprint?.master?.kdf }
        .distinctUntilChanged()
}
