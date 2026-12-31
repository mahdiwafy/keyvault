package com.mahdiwafy.keyvault.common.service.sshagent

import com.mahdiwafy.keyvault.common.model.DSecret
import com.mahdiwafy.keyvault.common.model.SshAgentFilter
import com.mahdiwafy.keyvault.common.model.testCipherFilterContext
import com.mahdiwafy.keyvault.common.usecase.GetCiphers
import com.mahdiwafy.keyvault.common.usecase.GetSshAgentFilter
import com.mahdiwafy.keyvault.common.usecase.WindowCoroutineScope
import com.mahdiwafy.keyvault.common.usecase.impl.GetSshAgentCiphersImpl
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.test.TestScope

/** The production filter of the agent's [ciphers], shared in the test's background scope. */
internal fun TestScope.testGetSshAgentCiphers(
    ciphers: Flow<List<DSecret>>,
    filter: Flow<SshAgentFilter>,
    dispatcher: CoroutineDispatcher,
) = GetSshAgentCiphersImpl(
    filterContext = testCipherFilterContext(),
    getCiphers = object : GetCiphers {
        override fun invoke(): Flow<List<DSecret>> = ciphers
    },
    getSshAgentFilter = object : GetSshAgentFilter {
        override fun invoke(): Flow<SshAgentFilter> = filter
    },
    windowCoroutineScope = object : WindowCoroutineScope, CoroutineScope by backgroundScope {},
    dispatcher = dispatcher,
)
