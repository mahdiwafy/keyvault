package com.mahdiwafy.keyvault.android.downloader

import android.app.Application
import android.content.Context
import com.mahdiwafy.keyvault.android.downloader.worker.ExportWorker
import com.mahdiwafy.keyvault.common.service.crypto.CryptoGenerator
import com.mahdiwafy.keyvault.common.service.dirs.DirsService
import com.mahdiwafy.keyvault.common.service.download.DownloadAttachmentSourceLoader
import com.mahdiwafy.keyvault.common.service.export.ExportVaultDataService
import com.mahdiwafy.keyvault.common.service.export.KdbxExportService
import com.mahdiwafy.keyvault.common.service.export.impl.ExportManagerBase
import com.mahdiwafy.keyvault.common.service.session.VaultSessionLocker
import com.mahdiwafy.keyvault.common.usecase.DateFormatter
import com.mahdiwafy.keyvault.common.usecase.DownloadAttachmentMetadata
import com.mahdiwafy.keyvault.common.usecase.WindowCoroutineScope
import com.mahdiwafy.keyvault.util.zip.ZipService

class ExportManagerImpl(

    windowCoroutineScope: WindowCoroutineScope,
    cryptoGenerator: CryptoGenerator,
    exportVaultDataService: ExportVaultDataService,
    kdbxExportService: KdbxExportService,
    dirsService: DirsService,
    zipService: ZipService,
    dateFormatter: DateFormatter,
    downloadSourceLoader: DownloadAttachmentSourceLoader,
    downloadAttachmentMetadata: DownloadAttachmentMetadata,
    vaultSessionLocker: VaultSessionLocker,
    private val context: Context,
) : ExportManagerBase(
    windowCoroutineScope = windowCoroutineScope,
    cryptoGenerator = cryptoGenerator,
    exportVaultDataService = exportVaultDataService,
    kdbxExportService = kdbxExportService,
    dirsService = dirsService,
    zipService = zipService,
    dateFormatter = dateFormatter,
    downloadSourceLoader = downloadSourceLoader,
    downloadAttachmentMetadata = downloadAttachmentMetadata,
    vaultSessionLocker = vaultSessionLocker,
    onLaunch = { id ->
        val args = ExportWorker.Args(
            exportId = id,
        )
        ExportWorker.enqueueOnce(
            context = context,
            args = args,
        )
    }
)
