package com.mahdiwafy.keyvault.provider.bitwarden.usecase

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.io.map
import com.mahdiwafy.keyvault.common.service.relays.repo.GeneratorEmailRelayRepository
import com.mahdiwafy.keyvault.common.usecase.RemoveEmailRelayById

/**
 * @author Wafy
 */
class RemoveEmailRelayByIdImpl(
    private val generatorEmailRelayRepository: GeneratorEmailRelayRepository,
) : RemoveEmailRelayById {
    companion object {
        private const val TAG = "RemoveEmailRelayById.bitwarden"
    }

    override fun invoke(
        emailRelayIds: Set<String>,
    ): IO<Unit> = performRemoveEmailRelay(
        emailRelayIds = emailRelayIds,
    ).map { Unit }

    private fun performRemoveEmailRelay(
        emailRelayIds: Set<String>,
    ) = generatorEmailRelayRepository
        .removeByIds(emailRelayIds)
}
