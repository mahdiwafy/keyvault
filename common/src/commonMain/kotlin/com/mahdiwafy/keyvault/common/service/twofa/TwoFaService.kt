package com.mahdiwafy.keyvault.common.service.twofa

import com.mahdiwafy.keyvault.common.io.IO

interface TwoFaService {
    val version: String

    fun get(): IO<List<TwoFaServiceInfo>>
}
