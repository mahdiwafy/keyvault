package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.service.settings.SettingsReadWriteRepository
import com.mahdiwafy.keyvault.common.usecase.PutAutofillKeyboardMoveToNextField

class PutAutofillKeyboardMoveToNextFieldImpl(
    private val settingsReadWriteRepository: SettingsReadWriteRepository,
) : PutAutofillKeyboardMoveToNextField {
    override fun invoke(moveToNextField: Boolean): IO<Unit> = settingsReadWriteRepository
        .setAutofillKeyboardMoveToNextField(moveToNextField)
}
