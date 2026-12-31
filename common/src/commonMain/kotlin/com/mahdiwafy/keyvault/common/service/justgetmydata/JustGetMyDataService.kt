package com.mahdiwafy.keyvault.common.service.justgetmydata

import com.mahdiwafy.keyvault.common.io.IO

interface JustGetMyDataService {
    fun get(): IO<List<JustGetMyDataServiceInfo>>
}
