package com.mahdiwafy.keyvault.provider.bitwarden.usecase

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.io.map
import com.mahdiwafy.keyvault.common.model.AccountId
import com.mahdiwafy.keyvault.common.model.FolderHierarchyMode
import com.mahdiwafy.keyvault.common.usecase.ResolveFolderHierarchyMode
import com.mahdiwafy.keyvault.core.store.bitwarden.BitwardenToken
import com.mahdiwafy.keyvault.core.store.bitwarden.NativeAccountToken
import com.mahdiwafy.keyvault.provider.bitwarden.repository.ServiceTokenRepository
import com.mahdiwafy.keyvault.core.store.bitwarden.UnknownServiceToken

class ResolveFolderHierarchyModeImpl(
    private val tokenRepository: ServiceTokenRepository,
) : ResolveFolderHierarchyMode {
    override fun invoke(accountId: AccountId): IO<FolderHierarchyMode> =
        tokenRepository
            .getById(accountId)
            .map { token ->
                when (token) {
                    is BitwardenToken -> FolderHierarchyMode.Path
                    is NativeAccountToken -> FolderHierarchyMode.ParentId
                    is UnknownServiceToken -> FolderHierarchyMode.Path
                    null -> error("Account ${accountId.id} does not exist.")
                }
            }
}
