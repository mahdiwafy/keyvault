package com.mahdiwafy.keyvault.provider.bitwarden.usecase

import com.mahdiwafy.keyvault.common.model.DAccount
import com.mahdiwafy.keyvault.common.usecase.GetAccounts
import com.mahdiwafy.keyvault.core.store.bitwarden.NativeAccountToken
import com.mahdiwafy.keyvault.feature.localization.textResource
import com.mahdiwafy.keyvault.platform.LeContext
import com.mahdiwafy.keyvault.provider.bitwarden.mapper.labelRes
import com.mahdiwafy.keyvault.provider.bitwarden.mapper.toDomain
import com.mahdiwafy.keyvault.provider.bitwarden.repository.ServiceTokenRepository
import kotlin.coroutines.CoroutineContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map

/**
 * @author Wafy
 */
class GetAccountsImpl(
    private val tokenRepository: ServiceTokenRepository,
    private val context: LeContext,
    private val dispatcher: CoroutineContext = Dispatchers.Default,
) : GetAccounts {
    companion object {
        private const val TAG = "GetAccounts"
    }

    override fun invoke(): Flow<List<DAccount>> = tokenRepository
        .get()
        .map { list ->
            // A native account shows the name of its type in place of a host.
            val nativeHosts = NativeAccountToken.Type.entries
                .associateWith { type -> textResource(type.labelRes, context) }
            list
                .mapNotNull { token -> token.toDomain(nativeHost = nativeHosts::getValue) }
                .sorted()
        }
        .flowOn(dispatcher)
}
