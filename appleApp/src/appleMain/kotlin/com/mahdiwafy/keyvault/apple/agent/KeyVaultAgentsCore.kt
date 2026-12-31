package com.mahdiwafy.keyvault.apple.agent

import com.mahdiwafy.keyvault.apple.KeyVaultCore
import com.mahdiwafy.keyvault.apple.cli.CliApprovalSnapshot
import com.mahdiwafy.keyvault.apple.cli.CliSession
import com.mahdiwafy.keyvault.apple.cli.observeCliApprovals
import com.mahdiwafy.keyvault.apple.cli.resolveCliRequest
import com.mahdiwafy.keyvault.apple.core.AgentFiltersSession
import com.mahdiwafy.keyvault.apple.core.CoreControllers
import com.mahdiwafy.keyvault.apple.core.KeyVaultCancellable
import com.mahdiwafy.keyvault.apple.environments.EnvironmentApprovalSnapshot
import com.mahdiwafy.keyvault.apple.environments.EnvironmentsSession
import com.mahdiwafy.keyvault.apple.environments.observeEnvironmentApprovals
import com.mahdiwafy.keyvault.apple.environments.resolveEnvironmentRequest
import com.mahdiwafy.keyvault.apple.gpgagent.GpgAgentHistorySnapshot
import com.mahdiwafy.keyvault.apple.gpgagent.GpgAgentRequestSnapshot
import com.mahdiwafy.keyvault.apple.gpgagent.GpgAgentSettingsSnapshot
import com.mahdiwafy.keyvault.apple.gpgagent.GpgAgentStatusSnapshot
import com.mahdiwafy.keyvault.apple.gpgtools.GpgToolsSession
import com.mahdiwafy.keyvault.apple.lists.CliAgentHistorySession
import com.mahdiwafy.keyvault.apple.lists.SshAgentHistorySession
import com.mahdiwafy.keyvault.apple.sshagent.SshAgentRequestSnapshot
import com.mahdiwafy.keyvault.apple.sshagent.SshAgentSettingsSnapshot
import com.mahdiwafy.keyvault.apple.sshagent.SshAgentStatusSnapshot
import com.mahdiwafy.keyvault.common.service.environment.EnvironmentAccess

/**
 * The SSH and GPG agents, GPG tools, the CLI agent and environments. Reached through
 * [KeyVaultCore.agents].
 */
@Suppress("TooManyFunctions") // One Swift-facing forwarder per bridge action.
class KeyVaultAgentsCore internal constructor(
    private val controllers: CoreControllers,
) {
    private val context get() = controllers.context
    private val sshAgentController get() = controllers.sshAgentController
    private val cliAgentController get() = controllers.cliAgentController
    private val gpgAgentController get() = controllers.gpgAgentController
    private val navigationStackController get() = controllers.navigationStackController
    private val readOnlyListsController get() = controllers.readOnlyListsController

    // SSH agent

    /** Starts and stops the agent with its setting. Main app only: the AutoFill extension must never spawn it. */
    fun startSshAgentApplier() = sshAgentController.startSshAgentApplier()

    fun setSshAgentEnabled(value: Boolean) = sshAgentController.setSshAgentEnabled(value)

    fun observeSshAgentRequests(
        onChange: (List<SshAgentRequestSnapshot>) -> Unit,
    ): KeyVaultCancellable = sshAgentController.observeSshAgentRequests(onChange)

    fun resolveSshAgentRequest(id: String, approved: Boolean) = sshAgentController.resolveSshAgentRequest(id, approved)

    fun observeSshAgentStatus(
        onChange: (SshAgentStatusSnapshot) -> Unit,
    ): KeyVaultCancellable = sshAgentController.observeSshAgentStatus(onChange)

    /** Starts and stops the agent of the CLI and the environments with their settings. Main app only. */
    fun startCliAgentApplier() = cliAgentController.start()

    // GPG agent

    /** Starts and stops the agent with its setting. Main app only: the AutoFill extension must never spawn it. */
    fun startGpgAgentApplier() = gpgAgentController.startGpgAgentApplier()

    fun setGpgAgentEnabled(value: Boolean) = gpgAgentController.setGpgAgentEnabled(value)

    fun retryGpgAgent() = gpgAgentController.retryGpgAgent()

    fun observeGpgAgentRequests(
        onChange: (List<GpgAgentRequestSnapshot>) -> Unit,
    ): KeyVaultCancellable = gpgAgentController.observeGpgAgentRequests(onChange)

    fun resolveGpgAgentRequest(id: String, approved: Boolean) = gpgAgentController.resolveGpgAgentRequest(id, approved)

    fun observeGpgAgentStatus(
        onChange: (GpgAgentStatusSnapshot) -> Unit,
    ): KeyVaultCancellable = gpgAgentController.observeGpgAgentStatus(onChange)

    fun observeGpgAgentSettings(
        onChange: (GpgAgentSettingsSnapshot) -> Unit,
    ): KeyVaultCancellable = gpgAgentController.observeGpgAgentSettings(onChange)

    fun setGpgAgentApprovalWindow(optionId: String) = gpgAgentController.setGpgAgentApprovalWindow(optionId)

    fun setGpgAgentApprovalTimeout(optionId: String) = gpgAgentController.setGpgAgentApprovalTimeout(optionId)

    fun setGpgAgentApprovalCachePolicy(optionId: String) = gpgAgentController.setGpgAgentApprovalCachePolicy(optionId)

    fun setGpgAgentDisplayKeyNames(value: Boolean) = gpgAgentController.setGpgAgentDisplayKeyNames(value)

    fun makeGpgAgentFiltersSession(): AgentFiltersSession =
        gpgAgentController.makeGpgAgentFiltersSession()

    fun observeGpgAgentHistory(
        onChange: (GpgAgentHistorySnapshot) -> Unit,
    ): KeyVaultCancellable = gpgAgentController.observeGpgAgentHistory(onChange)

    /** Clears without asking; confirm with the user first. */
    fun clearGpgAgentHistory() = gpgAgentController.clearGpgAgentHistory()

    fun makeEnvironmentsSession(): EnvironmentsSession = EnvironmentsSession(context).apply {
        navigationInterceptorProvider = { navigationStackController.interceptor(it) }
    }

    fun observeEnvironmentApprovals(onChange: (List<EnvironmentApprovalSnapshot>) -> Unit): KeyVaultCancellable =
        context.observeEnvironmentApprovals(onChange)

    fun provideEnvironmentDirectoryGrant(path: String, bookmark: String) =
        context.koin.get<EnvironmentAccess>().provideDirectoryGrant(path, bookmark)

    fun resolveEnvironmentRequest(id: String, approved: Boolean) =
        context.resolveEnvironmentRequest(id, approved) { navigationStackController.interceptor(it) }

    fun makeCliSession(): CliSession = CliSession(context)

    fun observeCliApprovals(onChange: (List<CliApprovalSnapshot>) -> Unit): KeyVaultCancellable =
        context.observeCliApprovals(onChange)

    fun resolveCliRequest(id: String, approved: Boolean) =
        context.resolveCliRequest(id, approved) { navigationStackController.interceptor(it) }

    fun makeGpgToolsSession(): GpgToolsSession = GpgToolsSession(context).apply {
        navigationInterceptorProvider = { navigationStackController.interceptor(it) }
    }

    /** History of the cipher [cipherId], or of every cipher when `null`. */
    fun makeSshAgentHistorySession(cipherId: String?): SshAgentHistorySession =
        readOnlyListsController.makeSshAgentHistorySession(cipherId)

    /**
     * Request log of the CLI agent: the [client] (`CLI`, `MCP` or `ENV`) log, or
     * the log of the environment [cipherId] across all clients.
     */
    fun makeCliAgentHistorySession(client: String?, cipherId: String?): CliAgentHistorySession =
        readOnlyListsController.makeCliAgentHistorySession(client, cipherId)

    /** Clears the [client] log without asking; confirm with the user first. */
    fun clearCliAgentHistory(client: String) = readOnlyListsController.clearCliAgentHistory(client)

    // SSH agent settings

    fun observeSshAgentSettings(
        onChange: (SshAgentSettingsSnapshot) -> Unit,
    ): KeyVaultCancellable = sshAgentController.observeSshAgentSettings(onChange)

    fun setSshAgentApprovalWindow(optionId: String) = sshAgentController.setSshAgentApprovalWindow(optionId)

    fun setSshAgentApprovalTimeout(optionId: String) = sshAgentController.setSshAgentApprovalTimeout(optionId)

    fun setAgentHistoryRetention(optionId: String) = sshAgentController.setAgentHistoryRetention(optionId)

    fun setSshAgentDisplayKeyNames(value: Boolean) = sshAgentController.setSshAgentDisplayKeyNames(value)

    fun makeSshAgentFiltersSession(): AgentFiltersSession =
        sshAgentController.makeSshAgentFiltersSession()
}
