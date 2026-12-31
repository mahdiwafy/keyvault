package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.service.settings.SettingsReadRepository
import com.mahdiwafy.keyvault.common.usecase.GetGlobalShortcuts

class GetGlobalShortcutsImpl(
    repository: SettingsReadRepository,
) : GetGlobalShortcuts {
    private val flow = repository.getGlobalShortcuts()

    override fun invoke() = flow
}
