package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.io.bind
import com.mahdiwafy.keyvault.common.io.ioEffect
import com.mahdiwafy.keyvault.common.service.dirs.DirsService
import com.mahdiwafy.keyvault.common.usecase.DateFormatter
import com.mahdiwafy.keyvault.common.usecase.GpgKeyPrivateExport
import com.mahdiwafy.keyvault.util.io.writeText

class GpgKeyPrivateExportImpl(
    private val dirsService: DirsService,
    private val dateFormatter: DateFormatter,
) : GpgKeyPrivateExport {
    override fun invoke(
        request: GpgKeyPrivateExport.Request,
    ): IO<String?> = ioEffect {
        val fileName = buildString {
            append("gpg_")
            append(request.fingerprint.gpgFileSafeSuffix())
            append('_')
            append(dateFormatter.gpgExportDateSuffix())
            append(".private.asc")
        }
        dirsService.saveToDownloads(fileName) { os ->
            os.writeText(request.privateKeyArmored)
        }.bind()
    }
}
