package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.service.settings.SettingsReadWriteRepository
import com.mahdiwafy.keyvault.common.usecase.PutMarkdown

class PutMarkdownImpl(
    private val settingsReadWriteRepository: SettingsReadWriteRepository,
) : PutMarkdown {
    override fun invoke(markdown: Boolean): IO<Unit> = settingsReadWriteRepository
        .setMarkdown(markdown)
}
