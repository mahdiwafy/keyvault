package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.model.DSecret
import com.mahdiwafy.keyvault.common.service.settings.SettingsReadWriteRepository
import com.mahdiwafy.keyvault.common.usecase.PutAutofillDefaultMatchDetection

class PutAutofillDefaultMatchDetectionImpl(
    private val settingsReadWriteRepository: SettingsReadWriteRepository,
) : PutAutofillDefaultMatchDetection {
    override fun invoke(
        matchDetection: DSecret.Uri.MatchType,
    ): IO<Unit> = settingsReadWriteRepository
        .setAutofillDefaultMatchDetection(matchDetection.name)
}
