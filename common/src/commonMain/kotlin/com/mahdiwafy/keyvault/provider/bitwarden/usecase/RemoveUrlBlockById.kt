package com.mahdiwafy.keyvault.provider.bitwarden.usecase

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.io.map
import com.mahdiwafy.keyvault.common.service.urlblock.UrlBlockRepository
import com.mahdiwafy.keyvault.common.usecase.RemoveUrlBlockById
import com.mahdiwafy.keyvault.common.usecase.RemoveUrlOverrideById

/**
 * @author Wafy
 */
class RemoveUrlBlockByIdImpl(
    private val urlBlockRepository: UrlBlockRepository,
) : RemoveUrlBlockById {
    override fun invoke(
        urlBlockIds: Set<String>,
    ): IO<Unit> = performRemoveUrlBlock(
        urlBlockIds = urlBlockIds,
    ).map { Unit }

    private fun performRemoveUrlBlock(
        urlBlockIds: Set<String>,
    ) = urlBlockRepository
        .removeByIds(urlBlockIds)
}
