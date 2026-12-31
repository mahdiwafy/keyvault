package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.io.bind
import com.mahdiwafy.keyvault.common.io.ioEffect
import com.mahdiwafy.keyvault.common.model.KeyPair
import com.mahdiwafy.keyvault.common.service.dirs.DirsService
import com.mahdiwafy.keyvault.common.usecase.DateFormatter
import com.mahdiwafy.keyvault.common.usecase.KeyPublicExport
import com.mahdiwafy.keyvault.util.io.writeText
import kotlin.time.Clock

class KeyPublicExportImpl(
    private val dirsService: DirsService,
    private val dateFormatter: DateFormatter,
) : KeyPublicExport {
    override fun invoke(
        parameter: KeyPair.KeyParameter,
    ): IO<String?> = ioEffect {
        val filePrefix = parameter.type.fileName
        val fileName = kotlin.run {
            val now = Clock.System.now()
            val dt = dateFormatter.formatDateTimeMachine(now)
            "${filePrefix}_$dt.pub"
        }
        dirsService.saveToDownloads(fileName) { os ->
            os.writeText(parameter.ssh)
        }.bind()
    }
}
