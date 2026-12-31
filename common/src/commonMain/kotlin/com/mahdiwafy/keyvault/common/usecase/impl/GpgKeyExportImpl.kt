package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.io.bind
import com.mahdiwafy.keyvault.common.io.ioEffect
import com.mahdiwafy.keyvault.common.service.dirs.DirsService
import com.mahdiwafy.keyvault.common.usecase.DateFormatter
import com.mahdiwafy.keyvault.common.usecase.GpgKeyExport
import com.mahdiwafy.keyvault.util.io.writeText
import com.mahdiwafy.keyvault.util.zip.ZipConfig
import com.mahdiwafy.keyvault.util.zip.ZipEntry
import com.mahdiwafy.keyvault.util.zip.ZipService

class GpgKeyExportImpl(
    private val dirsService: DirsService,
    private val zipService: ZipService,
    private val dateFormatter: DateFormatter,
) : GpgKeyExport {
    override fun invoke(
        request: GpgKeyExport.Request,
    ): IO<String?> = ioEffect {
        val filePrefix = "gpg_${request.fingerprint.gpgFileSafeSuffix()}"
        val fileName = "${filePrefix}_${dateFormatter.gpgExportDateSuffix()}.zip"
        dirsService.saveToDownloads(fileName) { os ->
            val entries = listOf(
                ZipEntry(
                    name = "$filePrefix.public.asc",
                    data = ZipEntry.Data.Out { sink ->
                        sink.writeText(request.publicKeyArmored)
                    },
                ),
                ZipEntry(
                    name = "$filePrefix.private.asc",
                    data = ZipEntry.Data.Out { sink ->
                        sink.writeText(request.privateKeyArmored)
                    },
                ),
            )
            zipService.zip(
                outputStream = os,
                config = ZipConfig(
                    encryption = null,
                ),
                entries = entries,
            )
        }.bind()
    }
}
