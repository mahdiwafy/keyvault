package com.mahdiwafy.keyvault.android.sshagent

import com.mahdiwafy.keyvault.android.agentbridge.AgentBridge
import com.mahdiwafy.keyvault.android.agentbridge.AgentBridgeReceiver

/** The broadcast target of the Termux SSH agent helper; its name is part of the helper's contract. */
class SshAgentReceiver : AgentBridgeReceiver(AgentBridge.SSH)
