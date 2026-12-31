package com.mahdiwafy.keyvault.provider.bitwarden.usecase

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.io.map
import com.mahdiwafy.keyvault.common.service.urloverride.UrlOverrideRepository
import com.mahdiwafy.keyvault.common.usecase.RemoveUrlOverrideById

/**
 * @author Wafy
 */
class RemoveUrlOverrideByIdImpl(
    private val urlOverrideRepository: UrlOverrideRepository,
) : RemoveUrlOverrideById {
    override fun invoke(
        urlOverrideIds: Set<String>,
    ): IO<Unit> = performRemoveUriOverride(
        urlOverrideIds = urlOverrideIds,
    ).map { Unit }

    private fun performRemoveUriOverride(
        urlOverrideIds: Set<String>,
    ) = urlOverrideRepository
        .removeByIds(urlOverrideIds)
}
