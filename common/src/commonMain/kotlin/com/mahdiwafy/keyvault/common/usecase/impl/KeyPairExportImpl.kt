package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.io.bind
import com.mahdiwafy.keyvault.common.io.ioEffect
import com.mahdiwafy.keyvault.common.model.KeyPair
import com.mahdiwafy.keyvault.common.service.dirs.DirsService
import com.mahdiwafy.keyvault.common.usecase.DateFormatter
import com.mahdiwafy.keyvault.common.usecase.KeyPairExport
import com.mahdiwafy.keyvault.util.io.writeText
import com.mahdiwafy.keyvault.util.zip.ZipConfig
import com.mahdiwafy.keyvault.util.zip.ZipEntry
import com.mahdiwafy.keyvault.util.zip.ZipService
import kotlin.time.Clock

class KeyPairExportImpl(
    private val dirsService: DirsService,
    private val zipService: ZipService,
    private val dateFormatter: DateFormatter,
) : KeyPairExport {
    override fun invoke(
        keyPair: KeyPair,
    ): IO<String?> = ioEffect {
        val filePrefix = keyPair.type.fileName
        val fileName = kotlin.run {
            val now = Clock.System.now()
            val dt = dateFormatter.formatDateTimeMachine(now)
            "${filePrefix}_$dt.zip"
        }
        dirsService.saveToDownloads(fileName) { os ->
            val entries = listOf(
                ZipEntry(
                    name = "$filePrefix.pub",
                    data = ZipEntry.Data.Out { sink ->
                        sink.writeText(keyPair.publicKey.ssh)
                    },
                ),
                ZipEntry(
                    name = filePrefix,
                    data = ZipEntry.Data.Out { sink ->
                        sink.writeText(keyPair.privateKey.ssh)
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
