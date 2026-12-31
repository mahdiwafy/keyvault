package com.mahdiwafy.keyvault.feature.imports

import com.mahdiwafy.keyvault.common.service.backup.BackupConfigRepository
import com.mahdiwafy.keyvault.common.service.backup.BackupStoreConfig
import com.mahdiwafy.keyvault.common.service.imports.ImportFormat
import com.mahdiwafy.keyvault.common.util.flow.EventFlow
import com.mahdiwafy.keyvault.feature.filepicker.FilePickerIntent
import com.mahdiwafy.keyvault.feature.home.settings.backups.pickBackupLocation
import com.mahdiwafy.keyvault.feature.navigation.state.RememberStateFlowScope
import com.mahdiwafy.keyvault.platform.isPortable
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/**
 * Asks for a file to import as [format], then opens it.
 */
internal fun ImportSourceFlow.pickFile(
    format: ImportFormat,
    filePicker: EventFlow<FilePickerIntent<*>>,
) {
    val intent = FilePickerIntent.OpenDocument(
        mimeTypes = FilePickerIntent.mimeTypesAll,
    ) { file ->
        if (file != null) {
            open(
                ref = ImportSourceRef.File(format, file),
                password = null,
            )
        }
    }
    filePicker.emit(intent)
}

/**
 * Asks for the key file of the database the prompt [step] unlocks.
 */
internal fun ImportSourceFlow.pickKeyFile(
    step: Step.Password,
    filePicker: EventFlow<FilePickerIntent<*>>,
) {
    val intent = FilePickerIntent.OpenDocument(
        mimeTypes = FilePickerIntent.mimeTypesAll,
    ) { file ->
        if (file != null) {
            setKeyFile(step, file)
        }
    }
    filePicker.emit(intent)
}

/**
 * Asks for a location of the same kind as [store], starting from its values,
 * then opens the backup there.
 */
internal fun RememberStateFlowScope.pickBackup(
    sourceFlow: ImportSourceFlow,
    store: BackupStoreConfig,
    filePicker: EventFlow<FilePickerIntent<*>>,
) {
    pickBackupLocation(
        current = store,
        filePicker = filePicker,
        write = false,
    ) { picked ->
        if (picked != null) {
            sourceFlow.open(
                ref = ImportSourceRef.Backup(picked),
                password = null,
            )
        }
    }
}

/**
 * Opens the backup configured in Settings › Backups, with its password.
 */
internal fun RememberStateFlowScope.openConfiguredBackup(
    sourceFlow: ImportSourceFlow,
    steps: ImportSteps,
    backupConfigRepository: BackupConfigRepository,
) {
    val loading = Step.Loading()
    steps.set(loading)
    screenScope.launch {
        val config = backupConfigRepository.getConfig().first()
        if (!config.store.isConfigured || (isPortable && !config.canRun())) {
            steps.move(loading, Step.Start)
            return@launch
        }
        sourceFlow.open(
            ref = ImportSourceRef.Backup(config.store, config.expectedRepoId),
            password = config.password,
            retry = Retry.ConfiguredBackup,
            expectedStep = loading,
        )
    }
}
