package com.mahdiwafy.keyvault.common.service.justdeleteme

import com.mahdiwafy.keyvault.common.io.IO

interface JustDeleteMeService {
    fun get(): IO<List<JustDeleteMeServiceInfo>>
}
