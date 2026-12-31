package com.mahdiwafy.keyvault.apple.settings

import com.mahdiwafy.keyvault.apple.core.RemoteSettingsSheets
import com.mahdiwafy.keyvault.apple.core.sessionKoin
import com.mahdiwafy.keyvault.common.io.launchIn
import com.mahdiwafy.keyvault.common.model.getOrNull
import com.mahdiwafy.keyvault.common.service.backup.BackupConfig
import com.mahdiwafy.keyvault.common.service.backup.BackupConfigRepository
import com.mahdiwafy.keyvault.common.service.backup.BackupStoreConfig
import com.mahdiwafy.keyvault.common.service.backup.failedOnPendingEncryptionUpgrade
import com.mahdiwafy.keyvault.common.service.backup.isBackupAvailable
import com.mahdiwafy.keyvault.common.service.googledrive.GoogleDriveAuthService
import com.mahdiwafy.keyvault.feature.s3.s3EndpointHostOrNull
import com.mahdiwafy.keyvault.feature.s3.locationUriOrNull
import com.mahdiwafy.keyvault.common.service.logging.LogLevel
import com.mahdiwafy.keyvault.common.service.logging.LogRepository
import com.mahdiwafy.keyvault.util.webdav.isValidWebDavCollectionUrl
import com.mahdiwafy.keyvault.common.usecase.RunBackupNow
import com.mahdiwafy.keyvault.common.usecase.TestBackupLocation
import com.mahdiwafy.keyvault.feature.home.settings.backups.AutomaticBackupsSettingsState
import com.mahdiwafy.keyvault.feature.home.settings.backups.automaticBackupsSettingsStateProducer
import com.mahdiwafy.keyvault.feature.navigation.NavigationIntent
import com.mahdiwafy.keyvault.apple.core.CoreContext
import com.mahdiwafy.keyvault.apple.core.KeyVaultCancellable
import com.mahdiwafy.keyvault.apple.core.collectOnMain
import com.mahdiwafy.keyvault.apple.core.newHeadlessStateFlowScope
import com.mahdiwafy.keyvault.res.Res
import com.mahdiwafy.keyvault.res.pref_item_automatic_backups_wizard_destination_title
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.flow.first
import org.jetbrains.compose.resources.getString
import org.koin.core.scope.Scope

/** Shared saved configuration and backup status; each setup wizard owns its editor. */
internal class BackupsController(
    private val ctx: CoreContext,
    /** Shows the producer's account picker and opens its import screen. */
    private val navigationInterceptor: (Scope) -> (NavigationIntent) -> Boolean,
) {
    // BackupConfigRepository is session-scoped; resolved per-session in
    // observeBackupSettings and cached for disableBackup.
    private var backupConfigRepositoryRef: BackupConfigRepository? = null

    private var manualRun: Job? = null

    private var latestBackupState: AutomaticBackupsSettingsState? = null
    private var backupOnChange: ((BackupSettingsSnapshot) -> Unit)? = null

    fun observeBackupSettings(
        onChange: (BackupSettingsSnapshot) -> Unit,
    ): KeyVaultCancellable {
        backupOnChange = onChange
        val subscription = ctx.launchSessionObserver(
            onLocked = {
                manualRun?.cancel()
                manualRun = null
                latestBackupState = null
                backupConfigRepositoryRef = null
                onChange(BackupSettingsSnapshot.empty)
            },
        ) { state ->
            // Configuration belongs to the unlocked vault; the shared use cases
            // resolve platform storage from its parent DI.
            val sessionKoin = state.sessionKoin
            val producer = try {
                val repository = sessionKoin.get<BackupConfigRepository>()
                ctx.publishOnMain {
                    backupConfigRepositoryRef = repository
                }
                ctx.koin.newHeadlessStateFlowScope(
                    name = "settings_automatic_backups",
                    scope = this,
                    navigationInterceptor = navigationInterceptor(sessionKoin),
                )
                    .automaticBackupsSettingsStateProducer(
                        backupConfigRepository = sessionKoin.get(),
                        runBackupNow = sessionKoin.get(),
                        upgradeBackupEncryption = sessionKoin.get(),
                        getAccounts = sessionKoin.get(),
                    )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Throwable) {
                ctx.koin.get<LogRepository>()
                    .post(
                        tag = "BackupsController",
                        message = "Backup initialization failed: ${e::class.simpleName}",
                        level = LogLevel.ERROR,
                    )
                ctx.publishOnMain {
                    latestBackupState = null
                    backupConfigRepositoryRef = null
                    onChange(BackupSettingsSnapshot(initializationFailed = true))
                }
                return@launchSessionObserver
            }
            producer.collectOnMain { loadable ->
                val s = loadable.getOrNull()
                latestBackupState = s
                onChange(projectBackup(s))
            }
        }
        return KeyVaultCancellable {
            subscription.cancel()
            latestBackupState = null
            backupConfigRepositoryRef = null
            backupOnChange = null
        }
    }

    private fun projectBackup(state: AutomaticBackupsSettingsState?): BackupSettingsSnapshot {
        if (state == null) return BackupSettingsSnapshot.empty
        val config = state.config
        val savedStore = config.store
        return BackupSettingsSnapshot(
            loaded = true,
            enabled = config.enabled,
            storeKind = savedStore.bridgeKind(),
            localPath = (savedStore as? BackupStoreConfig.Local)?.path,
            webDavUrl = (savedStore as? BackupStoreConfig.WebDav)?.url,
            webDavUsername = (savedStore as? BackupStoreConfig.WebDav)?.username,
            s3Location = (savedStore as? BackupStoreConfig.S3)?.locationUriOrNull(),
            s3EndpointHost = (savedStore as? BackupStoreConfig.S3)?.let { s3EndpointHostOrNull(it.endpoint) },
            googleDriveFolderName = (savedStore as? BackupStoreConfig.GoogleDrive)?.folderName,
            googleDriveAccountEmail = (savedStore as? BackupStoreConfig.GoogleDrive)?.account?.email,
            hasPassword = config.password != null,
            canUpgradeEncryption = state.canUpgradeEncryption,
            includeAttachments = config.includeAttachments,
            retentionMaxSnapshots = config.retention.maxSnapshots,
            lastSuccessfulBackupAtMs = state.status.lastSuccessfulBackupAt?.toEpochMilliseconds(),
            lastErrorMessage = state.status.lastErrorMessage,
            failedOnPendingEncryptionUpgrade = state.status.failedOnPendingEncryptionUpgrade,
            isDirty = state.status.isDirty,
            runningStep = state.status.currentRun?.step?.name,
            isRunning = state.status.currentRun != null || manualRun?.isActive == true,
        )
    }

    private fun reemitBackup() {
        backupOnChange?.invoke(projectBackup(latestBackupState))
    }

    fun makeBackupSetupSession(): BackupSetupSession {
        val sheets = RemoteSettingsSheets(ctx)
        // The sheet runs in the scope and with the DI of the editor's vault session.
        var sheetScope: CoroutineScope? = null
        var sheetKoin: Scope? = null
        val googleDrive = BackupSetupGoogleDrive(
            sheets = sheets,
            isAvailable = ctx.koin.get<GoogleDriveAuthService>().isBackupAvailable,
            open = open@{ route, transmitter, onChange ->
                val scope = sheetScope ?: return@open
                val koin = sheetKoin ?: return@open
                sheets.openGoogleDrive(scope, route, koin, transmitter, onChange)
            },
        )
        return makeBackupSetupSession(
            googleDrive = googleDrive,
            onEditorScope = { scope, koin ->
                sheetScope = scope
                sheetKoin = koin
            },
        )
    }

    private fun makeBackupSetupSession(
        googleDrive: BackupSetupGoogleDrive,
        onEditorScope: (CoroutineScope?, Scope?) -> Unit,
    ): BackupSetupSession = BackupSetupSession(googleDrive) { publish, complete ->
        var editor: BackupSetupEditor? = null
        val subscription = ctx.launchSessionObserver(onLocked = { complete() }) { state ->
            try {
                val repository = state.sessionKoin.get<BackupConfigRepository>()
                val testLocation = state.sessionKoin.get<TestBackupLocation>()
                val initial = repository.getConfig().first()
                val invalidDestinationMessage = getString(
                    Res.string.pref_item_automatic_backups_wizard_destination_title,
                )
                ctx.publishOnMain {
                    val activeEditor = BackupSetupEditor(
                        initial = initial,
                        scope = this,
                        verify = { testLocation(it).invoke() },
                        save = { repository.setConfig(it).invoke() },
                        invalidDestinationMessage = invalidDestinationMessage,
                        publish = { publish(it, editor) },
                        complete = complete,
                    )
                    editor = activeEditor
                    onEditorScope(this, state.sessionKoin)
                    try {
                        activeEditor.publish()
                        awaitCancellation()
                    } finally {
                        onEditorScope(null, null)
                        googleDrive.sheets.cancel()
                        activeEditor.close()
                        editor = null
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Throwable) {
                ctx.koin.get<LogRepository>().post(
                    tag = "BackupsController",
                    message = "Backup setup initialization failed: ${e::class.simpleName}",
                    level = LogLevel.ERROR,
                )
                ctx.publishOnMain { publish(BackupSetupSnapshot(initializationFailed = true), null) }
            }
        }
        KeyVaultCancellable {
            // Invalidate actions synchronously, before coroutine cancellation finishes.
            editor?.close()
            editor = null
            subscription.cancel()
        }
    }

    fun isValidBackupWebDavUrl(url: String): Boolean = isValidWebDavCollectionUrl(url)

    fun importFromBackup() {
        latestBackupState?.onImport?.invoke()
    }

    fun upgradeBackupEncryption() {
        latestBackupState?.onUpgradeEncryption?.invoke()
    }

    fun triggerBackupNow() {
        val state = latestBackupState ?: return
        if (state.status.currentRun != null || manualRun?.isActive == true) return
        manualRun = ctx.koin.get<RunBackupNow>()().launchIn(ctx.backgroundScope).also { job ->
            job.invokeOnCompletion { ctx.scope.launch { reemitBackup() } }
        }
        reemitBackup()
    }

    fun setBackupRetention(maxSnapshots: Int) {
        latestBackupState?.onRetentionChange?.invoke(maxSnapshots)
        reemitBackup()
    }

    fun disableBackup() {
        backupConfigRepositoryRef?.setConfig(BackupConfig())?.launchIn(ctx.scope)
    }
}
