package com.mahdiwafy.keyvault.sshe2e

import com.mahdiwafy.keyvault.integration.process.ProcessResult
import com.mahdiwafy.keyvault.integration.process.runProcess

class SshCli(
    val socket: String,
) {
    fun run(
        vararg args: String,
        stdin: ByteArray? = null,
        timeoutSeconds: Long = 30,
    ): ProcessResult = runProcess(args.toList(), stdin, timeoutSeconds) {
        environment()["SSH_AUTH_SOCK"] = socket
    }
}
