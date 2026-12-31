package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.exception.watchtower.TwoFaDisabledException
import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.io.flatMap
import com.mahdiwafy.keyvault.common.io.ioRaise
import com.mahdiwafy.keyvault.common.io.toIO
import com.mahdiwafy.keyvault.common.service.passkey.PassKeyService
import com.mahdiwafy.keyvault.common.service.passkey.PassKeyServiceInfo
import com.mahdiwafy.keyvault.common.usecase.GetCheckPasskeys
import com.mahdiwafy.keyvault.common.usecase.GetPasskeys

class GetPasskeysImpl(
    private val passKeyService: PassKeyService,
    private val getCheckPasskeys: GetCheckPasskeys,
) : GetPasskeys {
    override fun invoke(): IO<List<PassKeyServiceInfo>> = getCheckPasskeys()
        .toIO()
        .flatMap { enabled ->
            if (!enabled) {
                val e = TwoFaDisabledException()
                return@flatMap ioRaise(e)
            }

            passKeyService.get()
        }
}
