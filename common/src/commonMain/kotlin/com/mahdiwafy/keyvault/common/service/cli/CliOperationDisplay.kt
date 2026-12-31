package com.mahdiwafy.keyvault.common.service.cli

import com.mahdiwafy.keyvault.common.service.agent.sanitizedAgentDisplayValue
import com.mahdiwafy.keyvault.feature.cli.MAX_CLI_COMMAND_DISPLAY_LENGTH
import com.mahdiwafy.keyvault.feature.cli.cliCommandLine

// The CLI reports the command it starts and its directory; never show them unescaped.

/** The command that `keyvault run` starts, escaped for a prompt. */
fun CliOperation.Run.displayCommand(): String? = cliCommandLine(command)
    .sanitizedAgentDisplayValue(MAX_CLI_COMMAND_DISPLAY_LENGTH)

/** The directory that `keyvault run` starts the command in, escaped for a prompt. */
fun CliOperation.Run.displayWorkingDirectory(): String? = workingDirectory
    .sanitizedAgentDisplayValue(MAX_CLI_COMMAND_DISPLAY_LENGTH)
