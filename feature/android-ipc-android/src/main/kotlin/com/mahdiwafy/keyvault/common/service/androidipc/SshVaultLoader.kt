package com.mahdiwafy.keyvault.common.service.androidipc

import com.mahdiwafy.keyvault.common.model.DSecret
import com.mahdiwafy.keyvault.common.model.MasterSession
import com.mahdiwafy.keyvault.common.model.filterCiphers
import com.mahdiwafy.keyvault.common.service.session.SshAgentSessionAccess
import com.mahdiwafy.keyvault.common.service.sshagent.isEligibleForSshAgent
import com.mahdiwafy.keyvault.common.usecase.GetCiphers
import com.mahdiwafy.keyvault.common.usecase.GetSshAgentFilter
import com.mahdiwafy.keyvault.common.usecase.GetVaultSession
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext

internal data class SshVault(
    val session: MasterSession.Key,
    val keys: List<DSecret>,
)

/**
 * Loads the SSH keys available over Android IPC from the unlocked
 * vault, or null while the vault is locked.
 */
internal class SshVaultLoader(
    private val getVaultSession: GetVaultSession,
    private val sessionAccess: SshAgentSessionAccess,
    private val getSshAgentFilter: GetSshAgentFilter,
) {
    suspend fun load(): SshVault? = withContext(Dispatchers.IO) {
        val session = getVaultSession.valueOrNull as? MasterSession.Key
            ?: return@withContext null
        val dependencies = sessionAccess(session) ?: return@withContext null
        val getCiphers = dependencies.getCiphers
        val eligible = getCiphers()
            .first()
            .filter(DSecret::isEligibleForSshAgent)
        val keys = getSshAgentFilter()
            .first()
            .filterCiphers(
                context = dependencies.filterContext,
                ciphers = eligible,
            )
        SshVault(
            session = session,
            keys = keys,
        )
    }
}
