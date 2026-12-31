package com.mahdiwafy.keyvault.common.service.browser

import com.mahdiwafy.keyvault.common.service.cli.agent.CliAgentAnswer
import com.mahdiwafy.keyvault.common.service.cli.agent.CliAgentMessages

/** Streams that [onOpen] answers, with WebSocket off as [UnsupportedBrowserExtension] has it. */
class FakeBrowserExtensionStreams(
    private val onOpen: suspend (CliAgentMessages.BrowserOpenRequest) -> CliAgentAnswer,
) : BrowserExtensionStreams by UnsupportedBrowserExtension {
    override suspend fun open(request: CliAgentMessages.BrowserOpenRequest): CliAgentAnswer = onOpen(request)
}
