package com.mahdiwafy.keyvault.common.service.sshagent

import com.mahdiwafy.keyvault.common.service.agent.AgentApprovalBroker
import com.mahdiwafy.keyvault.common.service.agent.AgentManager
import com.mahdiwafy.keyvault.common.service.agent.denyWhenSessionEnds
import com.mahdiwafy.keyvault.common.service.agent.macosDevAgentSocketPath
import com.mahdiwafy.keyvault.common.service.crypto.CryptoGenerator
import com.mahdiwafy.keyvault.common.service.logging.LogRepository
import com.mahdiwafy.keyvault.common.service.pendinghistory.PendingUsageHistoryQueue
import com.mahdiwafy.keyvault.common.service.session.SshAgentSessionAccess
import com.mahdiwafy.keyvault.common.usecase.GetSshAgentApprovalCachePolicy
import com.mahdiwafy.keyvault.common.usecase.GetSshAgentApprovalTimeout
import com.mahdiwafy.keyvault.common.usecase.GetSshAgentApprovalWindow
import com.mahdiwafy.keyvault.common.usecase.GetSshAgentFilter
import com.mahdiwafy.keyvault.common.usecase.GetVaultSession
import com.mahdiwafy.keyvault.util.agentipc.AgentIpcExpectedPeer
import com.mahdiwafy.keyvault.util.agentipc.AgentIpcLocation
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.first

/**
 * Manages the lifecycle of the keyvault-ssh-agent Rust binary.
 *
 * The generic process/socket lifecycle lives in [AgentManager]; this
 * subclass wires up the SSH-specific IPC server and routes sign-request
 * approval prompts to the UI via [approvals].
 */
class SshAgentManager(
    logRepository: LogRepository,
    cryptoGenerator: CryptoGenerator,
    private val getVaultSession: GetVaultSession,
    private val sessionAccess: SshAgentSessionAccess,
    private val getSshAgentApprovalWindow: GetSshAgentApprovalWindow,
    private val getSshAgentApprovalCachePolicy: GetSshAgentApprovalCachePolicy,
    private val getSshAgentApprovalTimeout: GetSshAgentApprovalTimeout,
    private val getSshAgentFilter: GetSshAgentFilter,
    private val sshAgentPublicKeyRepository: SshAgentPublicKeyRepository,
    private val pendingUsageHistoryQueue: PendingUsageHistoryQueue? = null,
) : AgentManager(
    logRepository = logRepository,
    cryptoGenerator = cryptoGenerator,
    config = Config(
        tag = "SshAgentManager",
        displayName = "SSH agent",
        binaryBaseName = "keyvault-ssh-agent",
        ipcSocketPrefix = "keyvault-ipc",
        agentSocketArg = "--ssh-socket",
        agentSocketLogLabel = "SSH socket",
        defaultAgentSocketPath = macosDevAgentSocketPath("ssh-agent.sock"),
    ),
) {
    /**
     * Pending approval requests from the SSH agent. The UI shows an
     * approval dialog for each and responds to it; a request that is not
     * answered before it expires is denied.
     */
    val approvals = AgentApprovalBroker<SshAgentApprovalRequest>(
        idOf = { it.id },
        promptTimeout = { getSshAgentApprovalTimeout().first() },
    )

    override fun createIpcServer(
        authToken: ByteArray,
        sessionId: String,
        scope: CoroutineScope,
    ): IpcServerRunner {
        scope.launch { approvals.denyWhenSessionEnds(getVaultSession()) }
        val ipcServer = SshAgentIpcServer(
            logRepository = logRepository,
            getVaultSession = getVaultSession,
            sessionAccess = sessionAccess,
            getSshAgentApprovalWindow = getSshAgentApprovalWindow,
            getSshAgentApprovalCachePolicy = getSshAgentApprovalCachePolicy,
            getSshAgentFilter = getSshAgentFilter,
            sshAgentPublicKeyRepository = sshAgentPublicKeyRepository,
            pendingUsageHistoryQueue = pendingUsageHistoryQueue,
            authToken = authToken,
            scope = scope,
            sessionId = sessionId,
            onApprovalRequest = { prompt ->
                val result = approvals.request { expiresAt ->
                    prompt.toApprovalRequest(
                        id = cryptoGenerator.uuid(),
                        expiresAt = expiresAt,
                    )
                }
                result == AgentApprovalBroker.Result.Approved
            },
        )
        return object : IpcServerRunner {
            override fun bind(location: AgentIpcLocation) = ipcServer.bind(location)

            override suspend fun serve(expectedPeer: suspend () -> AgentIpcExpectedPeer) {
                ipcServer.serve(expectedPeer)
            }

            override fun close() {
                ipcServer.close()
            }
        }
    }
}
