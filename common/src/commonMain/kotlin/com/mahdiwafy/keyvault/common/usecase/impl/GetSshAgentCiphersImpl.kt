package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.model.CipherFilterContext
import com.mahdiwafy.keyvault.common.model.DSecret
import com.mahdiwafy.keyvault.common.model.filterCiphers
import com.mahdiwafy.keyvault.common.service.sshagent.isEligibleForSshAgent
import com.mahdiwafy.keyvault.common.usecase.GetCiphers
import com.mahdiwafy.keyvault.common.usecase.GetSshAgentCiphers
import com.mahdiwafy.keyvault.common.usecase.GetSshAgentFilter
import com.mahdiwafy.keyvault.common.usecase.WindowCoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.shareIn
import kotlin.coroutines.CoroutineContext

class GetSshAgentCiphersImpl(
    filterContext: CipherFilterContext,
    getCiphers: GetCiphers,
    getSshAgentFilter: GetSshAgentFilter,
    windowCoroutineScope: WindowCoroutineScope,
    dispatcher: CoroutineContext = Dispatchers.Default,
) : GetSshAgentCiphers {
    // Shared, so that each reader doesn't filter the whole vault again.
    private val sharedFlow = combine(
        getCiphers(),
        getSshAgentFilter()
            .map { it.normalize() },
    ) { ciphers, filter ->
        val eligibleCiphers = ciphers
            .filter { it.isEligibleForSshAgent() }
        filter.filterCiphers(
            context = filterContext,
            ciphers = eligibleCiphers,
        )
    }
        .distinctUntilChanged()
        .flowOn(dispatcher)
        .shareIn(windowCoroutineScope, SharingStarted.WhileSubscribed(5000L), replay = 1)

    override fun invoke(): Flow<List<DSecret>> = sharedFlow
}
