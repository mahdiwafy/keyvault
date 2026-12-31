package com.mahdiwafy.keyvault.feature.home.settings.backups

import com.mahdiwafy.keyvault.common.service.backup.BackupStoreKind
import com.mahdiwafy.keyvault.common.usecase.DateFormatter
import com.mahdiwafy.keyvault.feature.auth.common.TextFieldModel
import com.mahdiwafy.keyvault.feature.filepicker.FilePickerIntent
import kotlinx.coroutines.flow.Flow

internal data class AutomaticBackupsSetupState(
    val data: BackupSetupData,
    val dateFormatter: DateFormatter,
    val password: TextFieldModel,
    val confirmationPassword: TextFieldModel,
    val filePickerIntentFlow: Flow<FilePickerIntent<*>>,
    val onStoreKindChange: (BackupStoreKind) -> Unit,
    val onLocationClick: (() -> Unit)?,
    val onIncludeAttachmentsChange: ((Boolean) -> Unit)?,
    val onRetentionChange: ((Int) -> Unit)?,
    val onBack: () -> Unit,
    val onContinue: (() -> Unit)?,
    val onDiscard: () -> Unit,
    val onDismissDiscard: () -> Unit,
)
