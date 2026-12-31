package com.mahdiwafy.keyvault.common.service.gpgagent

import com.mahdiwafy.keyvault.common.service.agent.AGENT_APPROVAL_PROMPT_TIMEOUT
import com.mahdiwafy.keyvault.common.service.agent.AgentApprovalBroker
import com.mahdiwafy.keyvault.common.service.agent.AgentIpcAuthenticator
import com.mahdiwafy.keyvault.common.service.agent.AgentIpcMessages
import com.mahdiwafy.keyvault.common.service.agent.AgentIpcServerHost
import com.mahdiwafy.keyvault.common.service.agent.asAgentByteStream
import com.mahdiwafy.keyvault.common.service.agent.checkAndLog
import com.mahdiwafy.keyvault.common.service.agent.serveFramed
import com.mahdiwafy.keyvault.common.service.gpgagent.impl.GpgAgentRequestProcessorImpl
import com.mahdiwafy.keyvault.common.service.logging.LogRepository
import com.mahdiwafy.keyvault.common.service.pendinghistory.PendingUsageHistoryQueue
import com.mahdiwafy.keyvault.common.service.session.GpgAgentSessionAccess
import com.mahdiwafy.keyvault.common.usecase.GetGpgAgentApprovalCachePolicy
import com.mahdiwafy.keyvault.common.usecase.GetGpgAgentApprovalCachePolicyNoOp
import com.mahdiwafy.keyvault.common.usecase.GetGpgAgentApprovalWindow
import com.mahdiwafy.keyvault.common.usecase.GetGpgAgentApprovalWindowNoOp
import com.mahdiwafy.keyvault.common.usecase.GetGpgAgentFilter
import com.mahdiwafy.keyvault.common.usecase.GetVaultSession
import com.mahdiwafy.keyvault.crypto.NativeGpgAgentCrypto
import com.mahdiwafy.keyvault.util.agentipc.AgentIpcExpectedPeer
import com.mahdiwafy.keyvault.util.agentipc.AgentIpcLocation
import kotlinx.coroutines.CoroutineScope
import kotlin.time.Duration

class GpgAgentIpcServer(
    private val logRepository: LogRepository,
    authToken: ByteArray,
    requestProcessor: GpgAgentRequestProcessor,
    maxConcurrentConnections: Int = 8,
) {
    companion object {
        private const val TAG = "GpgAgentIpcServer"
    }

    private val authenticator = AgentIpcAuthenticator(authToken)

    private val rpcHandler = GpgAgentRpcHandler(
        requestProcessor = requestProcessor,
        authenticate = { req ->
            authenticator.checkAndLog(req, logRepository, TAG, agentName = "GPG agent")
        },
    )

    constructor(
        logRepository: LogRepository,
        getVaultSession: GetVaultSession,
        sessionAccess: GpgAgentSessionAccess,
        getGpgAgentApprovalWindow: GetGpgAgentApprovalWindow = GetGpgAgentApprovalWindowNoOp,
        getGpgAgentApprovalCachePolicy: GetGpgAgentApprovalCachePolicy =
            GetGpgAgentApprovalCachePolicyNoOp,
        getGpgAgentFilter: GetGpgAgentFilter,
        authToken: ByteArray,
        scope: CoroutineScope,
        sessionId: String = "",
        maxConcurrentConnections: Int = 8,
        onApprovalRequest: suspend (GpgAgentApprovalPrompt) -> AgentApprovalBroker.Result =
            { AgentApprovalBroker.Result.Approved },
        approvalTimeout: suspend () -> Duration = { AGENT_APPROVAL_PROMPT_TIMEOUT },
        pendingUsageHistoryQueue: PendingUsageHistoryQueue? = null,
        gpgPublicKeyRepository: GpgPublicKeyRepository = GpgPublicKeyRepositoryEmpty,
    ) : this(
        logRepository = logRepository,
        authToken = authToken,
        requestProcessor = GpgAgentRequestProcessorImpl(
            logRepository = logRepository,
            crypto = NativeGpgAgentCrypto,
            getVaultSession = getVaultSession,
            sessionAccess = sessionAccess,
            getGpgAgentApprovalWindow = getGpgAgentApprovalWindow,
            getGpgAgentApprovalCachePolicy = getGpgAgentApprovalCachePolicy,
            getGpgAgentFilter = getGpgAgentFilter,
            scope = scope,
            gpgPublicKeyRepository = gpgPublicKeyRepository,
            pendingUsageHistoryQueue = pendingUsageHistoryQueue,
            sessionId = sessionId,
            onApprovalRequest = onApprovalRequest,
            approvalTimeout = approvalTimeout,
        ),
        maxConcurrentConnections = maxConcurrentConnections,
    )

    private val host = AgentIpcServerHost(
        logRepository = logRepository,
        tag = TAG,
        maxConnections = maxConcurrentConnections,
    )

    /**
     * Creates the private endpoint at [location], which exists once this
     * returns, and returns the value of the helper's `--ipc-socket`.
     */
    fun bind(location: AgentIpcLocation): String = host.bind(location)

    /**
     * Serves the helper's connections until [close]. Accepts nothing before
     * [expectedPeer] returns, and only connections of that process.
     */
    suspend fun serve(expectedPeer: suspend () -> AgentIpcExpectedPeer) {
        host.serve(expectedPeer) { connection ->
            GpgAgentPacketSession(rpcHandler, authenticatedByTransport = false)
                .serveFramed(connection.asAgentByteStream())
        }
    }

    /** Closes the endpoint and every connection, and erases the token. */
    fun close() {
        host.close()
        authenticator.close()
    }

    /** Processes the authentication handshake without opening a transport. */
    internal fun handleAuthenticate(
        requestId: Long,
        request: AgentIpcMessages.AuthenticateRequest,
    ): GpgAgentMessages.IpcResponse = rpcHandler.handleAuthenticate(requestId, request)
}
