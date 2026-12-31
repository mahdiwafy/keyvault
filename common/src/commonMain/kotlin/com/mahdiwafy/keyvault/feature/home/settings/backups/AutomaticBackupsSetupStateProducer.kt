package com.mahdiwafy.keyvault.feature.home.settings.backups

import androidx.compose.runtime.Composable
import com.mahdiwafy.keyvault.common.model.Loadable
import com.mahdiwafy.keyvault.common.service.backup.BackupConfigRepository
import com.mahdiwafy.keyvault.common.service.backup.BackupEnrollment
import com.mahdiwafy.keyvault.common.service.backup.isBackupAvailable
import com.mahdiwafy.keyvault.common.service.googledrive.GoogleDriveAuthService
import com.mahdiwafy.keyvault.common.usecase.DateFormatter
import com.mahdiwafy.keyvault.common.usecase.TestBackupLocation
import com.mahdiwafy.keyvault.common.util.flow.EventFlow
import com.mahdiwafy.keyvault.feature.auth.common.TextFieldModel
import com.mahdiwafy.keyvault.feature.filepicker.FilePickerIntent
import com.mahdiwafy.keyvault.feature.navigation.state.RememberStateFlowScope
import com.mahdiwafy.keyvault.feature.navigation.state.navigatePopSelf
import com.mahdiwafy.keyvault.feature.navigation.state.produceScreenState
import com.mahdiwafy.keyvault.platform.isPortable
import com.mahdiwafy.keyvault.res.Res
import com.mahdiwafy.keyvault.res.pref_item_automatic_backups_wizard_password_mismatch_error
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.plus
import org.koin.compose.currentKoinScope

@Composable
internal fun produceAutomaticBackupsSetupState(): Loadable<AutomaticBackupsSetupState> =
    with(currentKoinScope()) {
        val repository = get<BackupConfigRepository>()
        val testLocation = get<TestBackupLocation>()
        val dateFormatter = get<DateFormatter>()
        val enrollment = if (isPortable) get<BackupEnrollment>() else null
        val isGoogleDriveAvailable = enrollment == null && get<GoogleDriveAuthService>().isBackupAvailable
        produceScreenState(
            key = "automatic_backups_setup",
            initial = Loadable.Loading,
            args = arrayOf(repository, testLocation, isGoogleDriveAvailable, enrollment, dateFormatter),
        ) {
            automaticBackupsSetupStateProducer(
                repository = repository,
                testLocation = testLocation,
                isGoogleDriveAvailable = isGoogleDriveAvailable,
                enrollment = enrollment,
                dateFormatter = dateFormatter,
            )
        }
    }

private suspend fun RememberStateFlowScope.automaticBackupsSetupStateProducer(
    repository: BackupConfigRepository,
    testLocation: TestBackupLocation,
    isGoogleDriveAvailable: Boolean,
    enrollment: BackupEnrollment?,
    dateFormatter: DateFormatter,
): Flow<Loadable<AutomaticBackupsSetupState>> {
    val initial = repository.getConfig().first()
    val editor = AutomaticBackupsSetupEditor(
        initial = initial,
        scope = screenScope + Dispatchers.Main.immediate,
        verify = { testLocation(it).invoke() },
        save = { repository.setConfig(it).invoke() },
        onClose = ::navigatePopSelf,
        enrollment = enrollment,
        isGoogleDriveAvailable = isGoogleDriveAvailable,
    )
    val filePicker = EventFlow<FilePickerIntent<*>>()
    val mismatchError = translate(Res.string.pref_item_automatic_backups_wizard_password_mismatch_error)
    interceptBackPress(flowOf(editor::back))

    fun pickLocation() {
        if (editor.state.value.isSaving) return
        pickBackupLocation(
            current = editor.state.value.config.store,
            filePicker = filePicker,
            write = true,
            enroll = enrollment != null,
            receive = editor.destinationReceiver(),
        )
    }

    val onDiscard = { editor.confirmDiscard(true) }
    val onDismissDiscard = { editor.confirmDiscard(false) }
    return editor.state.map { data ->
        val enabled = data.isEditable
        Loadable.Ok(
            AutomaticBackupsSetupState(
                data = data,
                dateFormatter = dateFormatter,
                password = TextFieldModel(
                    id = "backup_password",
                    text = data.config.password?.value.orEmpty(),
                    onChange = editor::setPassword.takeIf { enabled },
                ),
                confirmationPassword = TextFieldModel(
                    id = "backup_password_confirmation",
                    text = data.confirmationPassword,
                    error = mismatchError.takeIf { data.showPasswordMismatch },
                    onChange = editor::setConfirmationPassword.takeIf { enabled },
                ),
                filePickerIntentFlow = filePicker,
                onStoreKindChange = editor::selectStore,
                onLocationClick = ::pickLocation.takeIf { enabled },
                onIncludeAttachmentsChange = editor::setIncludeAttachments.takeIf { enabled },
                onRetentionChange = editor::setRetention.takeIf { enabled },
                onBack = editor::back,
                onContinue = editor::next.takeIf { data.canContinue },
                onDiscard = onDiscard,
                onDismissDiscard = onDismissDiscard,
            ),
        )
    }
}
