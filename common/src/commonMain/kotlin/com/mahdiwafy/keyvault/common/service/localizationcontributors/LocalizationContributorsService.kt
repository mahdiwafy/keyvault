package com.mahdiwafy.keyvault.common.service.localizationcontributors

import com.mahdiwafy.keyvault.common.io.IO

interface LocalizationContributorsService {
    fun get(): IO<List<LocalizationContributor>>
}
