package com.mahdiwafy.keyvault.common.service.sshagent

import com.mahdiwafy.keyvault.common.model.MasterSession
import com.mahdiwafy.keyvault.common.service.agent.AgentApprovalCacheIdentity
import com.mahdiwafy.keyvault.common.service.agent.AgentApprovalCachePolicy
import com.mahdiwafy.keyvault.common.service.agent.AgentApprovalWindowMemory
import com.mahdiwafy.keyvault.common.service.agent.flowBackedAgentApprovalCacheConfigProvider
import com.mahdiwafy.keyvault.common.service.agent.toApprovalCacheIdentity
import com.mahdiwafy.keyvault.common.usecase.GetSshAgentApprovalCachePolicy
import com.mahdiwafy.keyvault.common.usecase.GetSshAgentApprovalCachePolicyNoOp
import com.mahdiwafy.keyvault.common.usecase.GetSshAgentApprovalWindow
import com.mahdiwafy.keyvault.common.usecase.GetVaultSession
import com.mahdiwafy.keyvault.common.util.toHex
import kotlinx.coroutines.CoroutineScope

/**
 * Remembers granted signing approvals for the duration of the user's
 * "Remember key approvals" window, so repeated signatures with the same key
 * and caller do not re-prompt. Approvals are scoped to the currently unlocked
 * vault session and invalidated when the window setting changes, when it is
 * set to zero, or when the vault locks.
 */
class SshAgentApprovalWindowMemory(
    getSshAgentApprovalWindow: GetSshAgentApprovalWindow,
    getVaultSession: GetVaultSession,
    scope: CoroutineScope,
    getSshAgentApprovalCachePolicy: GetSshAgentApprovalCachePolicy =
        GetSshAgentApprovalCachePolicyNoOp,
) {
    private val approvalCacheConfig = getSshAgentApprovalCachePolicy.approvalCacheConfig
        ?: flowBackedAgentApprovalCacheConfigProvider(
            approvalWindow = getSshAgentApprovalWindow(),
            cachePolicy = getSshAgentApprovalCachePolicy(),
            scope = scope,
        )

    private val memory =
        AgentApprovalWindowMemory<SshApprovalCacheKey, AgentApprovalCachePolicy>(
            approvalCacheConfig = approvalCacheConfig,
            getVaultSession = getVaultSession,
            scope = scope,
        )

    suspend fun clearSession() {
        memory.clearSession()
    }

    suspend fun getOrGenerateSession(
        session: MasterSession.Key,
    ): Session = Session(memory.getOrGenerateSession(session))

    private fun SshAgentMessages.SignDataRequest.toApprovalCacheKey(
        policy: AgentApprovalCachePolicy,
    ): SshApprovalCacheKey? {
        val callerIdentity = caller.toApprovalCacheIdentity(policy)
            ?: return null
        val publicKeyToken = decodeSshPublicKeyBlob(publicKey)
            ?.toHex()
            ?: publicKey.trim()
        return SshApprovalCacheKey(
            publicKeyToken = publicKeyToken,
            callerIdentity = callerIdentity,
        )
    }

    inner class Session internal constructor(
        private val session: AgentApprovalWindowMemory<SshApprovalCacheKey, AgentApprovalCachePolicy>.Session,
    ) {
        val generation: Long
            get() = session.generation

        suspend fun access(
            request: SshAgentMessages.SignDataRequest,
        ): Access = Access(
            session.access { policy -> request.toApprovalCacheKey(policy) },
        )
    }

    inner class Access internal constructor(
        private val access: AgentApprovalWindowMemory<SshApprovalCacheKey, AgentApprovalCachePolicy>.Access,
    ) {
        /** The original lookup result; use [canReuseNow] after suspending. */
        val isRemembered: Boolean
            get() = access.isRemembered

        fun canReuseNow(): Boolean = access.canReuseNow()

        suspend fun remember() {
            access.remember()
        }
    }

    internal data class SshApprovalCacheKey(
        val publicKeyToken: String,
        val callerIdentity: AgentApprovalCacheIdentity,
    )
}
