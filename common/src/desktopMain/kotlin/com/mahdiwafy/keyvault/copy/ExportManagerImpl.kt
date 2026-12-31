package com.mahdiwafy.keyvault.copy

import com.mahdiwafy.keyvault.common.model.ToastMessage
import com.mahdiwafy.keyvault.common.service.crypto.CryptoGenerator
import com.mahdiwafy.keyvault.common.service.dirs.DirsService
import com.mahdiwafy.keyvault.common.service.download.DownloadAttachmentSourceLoader
import com.mahdiwafy.keyvault.common.service.download.awaitNotificationResult
import com.mahdiwafy.keyvault.common.service.export.ExportVaultDataService
import com.mahdiwafy.keyvault.common.service.export.KdbxExportService
import com.mahdiwafy.keyvault.common.service.export.impl.ExportManagerBase
import com.mahdiwafy.keyvault.common.service.session.VaultSessionLocker
import com.mahdiwafy.keyvault.common.usecase.DateFormatter
import com.mahdiwafy.keyvault.common.usecase.DownloadAttachmentMetadata
import com.mahdiwafy.keyvault.common.usecase.ShowMessage
import com.mahdiwafy.keyvault.common.usecase.WindowCoroutineScope
import com.mahdiwafy.keyvault.feature.loading.getErrorReadableMessage
import com.mahdiwafy.keyvault.feature.localization.textResource
import com.mahdiwafy.keyvault.feature.navigation.state.TranslatorScope
import com.mahdiwafy.keyvault.platform.LeContext
import com.mahdiwafy.keyvault.res.*
import com.mahdiwafy.keyvault.res.Res
import com.mahdiwafy.keyvault.util.zip.ZipService
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch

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
    private val showMessage: ShowMessage,
    private val context: LeContext,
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
    onLaunch = { exportId ->
        GlobalScope.launch {
            val result = getNotificationProgress(exportId)
                ?.awaitNotificationResult() ?: return@launch
            result.fold(
                ifLeft = { e ->
                    val translator = TranslatorScope.of(context)
                    val message = ToastMessage(
                        title = textResource(Res.string.exportaccount_export_failure, context),
                        text = getErrorReadableMessage(e, translator).run { text ?: title },
                        type = ToastMessage.Type.ERROR,
                    )
                    showMessage.copy(message)
                },
                ifRight = {
                    val message = ToastMessage(
                        title = textResource(Res.string.exportaccount_export_success, context),
                        type = ToastMessage.Type.SUCCESS,
                    )
                    showMessage.copy(message)
                },
            )
        }
    },
)
