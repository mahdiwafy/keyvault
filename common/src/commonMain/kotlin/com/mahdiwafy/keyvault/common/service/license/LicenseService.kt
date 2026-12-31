package com.mahdiwafy.keyvault.common.service.license

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.service.license.model.License

interface LicenseService {
    fun get(): IO<List<License>>
}
