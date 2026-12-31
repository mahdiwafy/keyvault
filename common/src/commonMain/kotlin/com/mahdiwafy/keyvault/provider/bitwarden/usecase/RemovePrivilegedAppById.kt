package com.mahdiwafy.keyvault.provider.bitwarden.usecase

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.io.map
import com.mahdiwafy.keyvault.common.service.gpmprivapps.UserPrivilegedAppRepository
import com.mahdiwafy.keyvault.common.usecase.RemovePrivilegedAppById

/**
 * @author Wafy
 */
class RemovePrivilegedAppByIdImpl(
    private val userPrivilegedAppRepository: UserPrivilegedAppRepository,
) : RemovePrivilegedAppById {
    override fun invoke(
        urlBlockIds: Set<String>,
    ): IO<Unit> = performRemovePrivilegedAppBlock(
        privilegedAppIds = urlBlockIds,
    ).map { Unit }

    private fun performRemovePrivilegedAppBlock(
        privilegedAppIds: Set<String>,
    ) = userPrivilegedAppRepository
        .removeByIds(privilegedAppIds)
}
