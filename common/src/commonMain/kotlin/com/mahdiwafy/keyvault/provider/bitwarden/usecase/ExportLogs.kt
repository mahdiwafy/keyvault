package com.mahdiwafy.keyvault.provider.bitwarden.usecase

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.io.bind
import com.mahdiwafy.keyvault.common.io.ioEffect
import com.mahdiwafy.keyvault.common.service.dirs.DirsService
import com.mahdiwafy.keyvault.common.usecase.DateFormatter
import com.mahdiwafy.keyvault.common.usecase.ExportLogs
import com.mahdiwafy.keyvault.common.usecase.GetInMemoryLogs
import com.mahdiwafy.keyvault.util.io.toSource
import com.mahdiwafy.keyvault.util.zip.ZipConfig
import com.mahdiwafy.keyvault.util.zip.ZipEntry
import com.mahdiwafy.keyvault.util.zip.ZipService
import kotlin.time.Clock
import kotlinx.coroutines.flow.first

/**
 * @author Wafy
 */
class ExportLogsImpl(
    private val dirsService: DirsService,
    private val zipService: ZipService,
    private val dateFormatter: DateFormatter,
    private val getInMemoryLogs: GetInMemoryLogs,
) : ExportLogs {
    companion object {
        private const val TAG = "ExportLogs.bitwarden"
    }

    override fun invoke(
    ): IO<Unit> = ioEffect {
        val logs = getInMemoryLogs()
            .first()

        // Map log data to the plain text
        val txt = kotlin.run {
            logs
                .joinToString(separator = "\n") { log ->
                    val dateTime = dateFormatter.formatDateTimeMachine(log.createdAt)
                    "$dateTime  ${log.level.letter} ${log.tag} ${log.message}"
                }
        }

        val fileName = kotlin.run {
            val now = Clock.System.now()
            val dt = dateFormatter.formatDateTimeMachine(now)
            "keyvault_logs_$dt.zip"
        }
        dirsService.saveToDownloads(fileName) { os ->
            zipService.zip(
                outputStream = os,
                config = ZipConfig(
                ),
                entries = listOf(
                    ZipEntry(
                        name = "logs.txt",
                        data = ZipEntry.Data.In {
                            txt.toSource()
                        },
                    ),
                ),
            )
        }.bind()
    }

}
