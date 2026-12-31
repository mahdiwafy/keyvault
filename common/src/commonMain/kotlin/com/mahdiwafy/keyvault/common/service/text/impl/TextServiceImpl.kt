package com.mahdiwafy.keyvault.common.service.text.impl

import com.mahdiwafy.keyvault.common.model.FileResource
import com.mahdiwafy.keyvault.common.service.file.FileService
import com.mahdiwafy.keyvault.common.service.text.TextService
import com.mahdiwafy.keyvault.res.Res
import com.mahdiwafy.keyvault.util.io.toSource
import kotlinx.io.Source
import org.jetbrains.compose.resources.ExperimentalResourceApi

class TextServiceImpl(
    private val fileService: FileService,
) : TextService {
    @OptIn(ExperimentalResourceApi::class)
    override suspend fun readFromResources(
        fileResource: FileResource,
    ): Source = Res.readBytes(fileResource.name)
        .toSource()

    override fun readFromFile(uri: String) = fileService.readFromFile(uri)
}
