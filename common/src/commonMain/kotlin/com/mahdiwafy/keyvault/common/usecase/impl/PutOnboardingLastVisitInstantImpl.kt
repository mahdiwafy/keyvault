package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.service.settings.SettingsReadWriteRepository
import com.mahdiwafy.keyvault.common.usecase.PutOnboardingLastVisitInstant
import kotlin.time.Instant

class PutOnboardingLastVisitInstantImpl(
    private val settingsReadWriteRepository: SettingsReadWriteRepository,
) : PutOnboardingLastVisitInstant {
    override fun invoke(instant: Instant): IO<Unit> = settingsReadWriteRepository
        .setOnboardingLastVisitInstant(instant)
}
