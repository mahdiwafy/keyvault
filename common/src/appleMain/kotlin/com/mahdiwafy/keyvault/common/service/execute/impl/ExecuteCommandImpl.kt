package com.mahdiwafy.keyvault.common.service.execute.impl

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.io.ioEffect
import com.mahdiwafy.keyvault.common.service.execute.ExecuteCommand

class ExecuteCommandImpl : ExecuteCommand {
    override val interpreter: String? get() = null

    override fun invoke(command: String): IO<Unit> = ioEffect {
        throw UnsupportedOperationException("Command execution is not supported on iOS.")
    }
}
