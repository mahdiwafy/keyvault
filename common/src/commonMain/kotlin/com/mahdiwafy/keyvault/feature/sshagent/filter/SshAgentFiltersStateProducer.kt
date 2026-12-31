package com.mahdiwafy.keyvault.feature.sshagent.filter

import androidx.compose.runtime.Composable
import com.mahdiwafy.keyvault.common.model.CipherFilterContext
import com.mahdiwafy.keyvault.common.model.Loadable
import com.mahdiwafy.keyvault.common.model.SshAgentFilter
import com.mahdiwafy.keyvault.common.service.filter.GetCipherFilters
import com.mahdiwafy.keyvault.common.service.sshagent.isEligibleForSshAgent
import com.mahdiwafy.keyvault.common.usecase.GetAccounts
import com.mahdiwafy.keyvault.common.usecase.GetCiphers
import com.mahdiwafy.keyvault.common.usecase.GetCollections
import com.mahdiwafy.keyvault.common.usecase.GetFolders
import com.mahdiwafy.keyvault.common.usecase.GetOrganizations
import com.mahdiwafy.keyvault.common.usecase.GetProfiles
import com.mahdiwafy.keyvault.common.usecase.GetSshAgentFilter
import com.mahdiwafy.keyvault.common.usecase.GetTags
import com.mahdiwafy.keyvault.common.usecase.PutSshAgentFilter
import com.mahdiwafy.keyvault.feature.agent.filter.KeyAgentFiltersState
import com.mahdiwafy.keyvault.feature.agent.filter.keyAgentFiltersStateProducer
import com.mahdiwafy.keyvault.feature.navigation.state.RememberStateFlowScope
import com.mahdiwafy.keyvault.feature.navigation.state.produceScreenState
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.koin.compose.currentKoinScope

@Composable
fun produceSshAgentFiltersState() = with(currentKoinScope()) {
    produceSshAgentFiltersState(
        filterContext = get(),
        getCipherFilters = get(),
        getSshAgentFilter = get(),
        putSshAgentFilter = get(),
        getCiphers = get(),
        getAccounts = get(),
        getProfiles = get(),
        getTags = get(),
        getFolders = get(),
        getCollections = get(),
        getOrganizations = get(),
    )
}

@Composable
fun produceSshAgentFiltersState(
    filterContext: CipherFilterContext,
    getCipherFilters: GetCipherFilters,
    getSshAgentFilter: GetSshAgentFilter,
    putSshAgentFilter: PutSshAgentFilter,
    getCiphers: GetCiphers,
    getAccounts: GetAccounts,
    getProfiles: GetProfiles,
    getTags: GetTags,
    getFolders: GetFolders,
    getCollections: GetCollections,
    getOrganizations: GetOrganizations,
): Loadable<KeyAgentFiltersState> = produceScreenState(
    key = "ssh_agent_filters",
    initial = Loadable.Loading,
) {
    sshAgentFiltersStateProducer(
        filterContext = filterContext,
        getCipherFilters = getCipherFilters,
        getSshAgentFilter = getSshAgentFilter,
        putSshAgentFilter = putSshAgentFilter,
        getCiphers = getCiphers,
        getAccounts = getAccounts,
        getProfiles = getProfiles,
        getTags = getTags,
        getFolders = getFolders,
        getCollections = getCollections,
        getOrganizations = getOrganizations,
    )
}

suspend fun RememberStateFlowScope.sshAgentFiltersStateProducer(
    filterContext: CipherFilterContext,
    getCipherFilters: GetCipherFilters,
    getSshAgentFilter: GetSshAgentFilter,
    putSshAgentFilter: PutSshAgentFilter,
    getCiphers: GetCiphers,
    getAccounts: GetAccounts,
    getProfiles: GetProfiles,
    getTags: GetTags,
    getFolders: GetFolders,
    getCollections: GetCollections,
    getOrganizations: GetOrganizations,
): Flow<Loadable<KeyAgentFiltersState>> {
    return keyAgentFiltersStateProducer(
        filterContext = filterContext,
        getCipherFilters = getCipherFilters,
        savedFilters = getSshAgentFilter(),
        createFilter = ::SshAgentFilter,
        putFilter = putSshAgentFilter,
        eligibleKeys = getCiphers().map { ciphers -> ciphers.filter { it.isEligibleForSshAgent() } },
        getAccounts = getAccounts,
        getProfiles = getProfiles,
        getTags = getTags,
        getFolders = getFolders,
        getCollections = getCollections,
        getOrganizations = getOrganizations,
    )
}
