package com.mahdiwafy.keyvault.util.agentipc

import kotlin.test.Test
import kotlin.test.assertEquals

class AgentIpcLibraryTest {
    @Test
    fun nativeAbiMatchesTheBinding() {
        assertEquals(AGENT_IPC_ABI_VERSION, NativeAgentIpc.abiVersion())
    }
}
