package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.model.DGpgKeyserverState
import com.mahdiwafy.keyvault.common.service.gpgkeyserver.GpgKeyserverStateRepository
import com.mahdiwafy.keyvault.common.usecase.GetGpgKeyserverState
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged

class GetGpgKeyserverStateImpl(
    private val gpgKeyserverStateRepository: GpgKeyserverStateRepository,
) : GetGpgKeyserverState {
    override fun invoke(
        fingerprint: String,
    ): Flow<DGpgKeyserverState?> = gpgKeyserverStateRepository
        .getByFingerprint(fingerprint)
        .distinctUntilChanged()
}
