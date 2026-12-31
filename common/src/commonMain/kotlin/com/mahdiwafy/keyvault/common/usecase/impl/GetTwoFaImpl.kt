package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.exception.watchtower.TwoFaDisabledException
import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.io.flatMap
import com.mahdiwafy.keyvault.common.io.ioRaise
import com.mahdiwafy.keyvault.common.io.toIO
import com.mahdiwafy.keyvault.common.service.twofa.TwoFaService
import com.mahdiwafy.keyvault.common.service.twofa.TwoFaServiceInfo
import com.mahdiwafy.keyvault.common.usecase.GetCheckTwoFA
import com.mahdiwafy.keyvault.common.usecase.GetTwoFa

class GetTwoFaImpl(
    private val twoFaService: TwoFaService,
    private val getCheckTwoFA: GetCheckTwoFA,
) : GetTwoFa {
    override fun invoke(): IO<List<TwoFaServiceInfo>> = getCheckTwoFA()
        .toIO()
        .flatMap { enabled ->
            if (!enabled) {
                val e = TwoFaDisabledException()
                return@flatMap ioRaise(e)
            }

            twoFaService.get()
        }
}
