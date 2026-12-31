package com.mahdiwafy.keyvault.common.service.passkey

import com.mahdiwafy.keyvault.common.io.IO

interface PassKeyService {
    val version: String

    fun get(): IO<List<PassKeyServiceInfo>>
}
