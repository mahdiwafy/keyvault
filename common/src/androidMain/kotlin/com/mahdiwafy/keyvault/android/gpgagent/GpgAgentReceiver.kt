package com.mahdiwafy.keyvault.android.gpgagent

import com.mahdiwafy.keyvault.android.agentbridge.AgentBridge
import com.mahdiwafy.keyvault.android.agentbridge.AgentBridgeReceiver

/** The broadcast target of the Termux GPG agent helper; its name is part of the helper's contract. */
class GpgAgentReceiver : AgentBridgeReceiver(AgentBridge.GPG)
