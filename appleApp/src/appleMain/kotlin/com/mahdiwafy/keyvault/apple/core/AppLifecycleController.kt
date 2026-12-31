package com.mahdiwafy.keyvault.apple.core

import com.mahdiwafy.keyvault.common.AppWorker
import com.mahdiwafy.keyvault.common.io.bind
import com.mahdiwafy.keyvault.common.io.launchIn
import com.mahdiwafy.keyvault.common.model.LockReason
import com.mahdiwafy.keyvault.common.model.VaultState
import com.mahdiwafy.keyvault.common.service.session.VaultSessionLocker
import com.mahdiwafy.keyvault.common.service.session.VaultSessionPersister
import com.mahdiwafy.keyvault.common.usecase.ClearVaultSession
import com.mahdiwafy.keyvault.common.usecase.GetLocale
import com.mahdiwafy.keyvault.common.usecase.QueueSyncAll
import com.mahdiwafy.keyvault.common.usecase.WatchtowerSyncer
import com.mahdiwafy.keyvault.copy.AppleManagedImportFiles
import com.mahdiwafy.keyvault.feature.localization.TextHolder
import com.mahdiwafy.keyvault.platform.lifecycle.LeLifecycleState
import com.mahdiwafy.keyvault.res.Res
import com.mahdiwafy.keyvault.res.lock_reason_manually
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import org.koin.core.qualifier.named
import platform.Foundation.NSUserDefaults

/**
 * App-wide lifecycle: the process-wide startup wiring, the scene-phase mirror, the vault status and
 * "lock now". Its [init], run when [CoreControllers] constructs this controller in the main app, is the
 * Apple analogue of the desktop app's `Main.kt` bootstrap.
 */
internal class AppLifecycleController(
    private val ctx: CoreContext,
    initialScenePhase: KeyVaultScenePhase,
) {
    private val vaultSessionPersister: VaultSessionPersister by lazy { ctx.koin.get() }
    private val vaultSessionLocker: VaultSessionLocker by lazy { ctx.koin.get() }
    private val clearVaultSession: ClearVaultSession by lazy { ctx.koin.get() }

    /**
     * Drives the shared [AppWorker]: while it is `>= STARTED` the worker keeps the
     * session's notifications hub (live sync) connected and re-runs the on-start
     * QueueSyncAll. A quiet launch supplies BACKGROUND, so the lock timer runs for a
     * restored vault. A launch with a main window supplies ACTIVE; the timer arms when
     * that window leaves.
     */
    private val sceneLifecycle = AppSceneLifecycle(initialScenePhase) {
        com.mahdiwafy.keyvault.core.session.usecase.AppleBiometricAvailability.refresh()
    }
    val lifecycleStateFlow = sceneLifecycle.state

    init {
        if (ctx.runtime == KeyVaultRuntime.APP) {
            startAppWorkers()
        }
    }

    private fun startAppWorkers() {
        // The shared sync worker tracks the vault session itself and only runs once
        // unlocked, so no gating is needed here (the same entry point as desktop).
        val appWorker = ctx.koin.get<AppWorker>(qualifier = named(AppWorker.Feature.SYNC))
        appWorker.launch(ctx.backgroundScope, lifecycleStateFlow)

        // Write (or clear) the persisted master key, so the vault survives app
        // restarts while "Keep the vault unlocked" is on.
        startVaultPersist()

        // "Auto-lock after": while the app is in the foreground the session is
        // kept alive; once it leaves the foreground the locker schedules a lock.
        startVaultSessionLocker()

        // Mirror the in-app language override into AppleLanguages so the shared
        // string resources resolve to the chosen language on the next launch.
        startLocaleApplier(ctx)

        // Picked-file copies belong to the forms of a previous process;
        // a form that got cancelled never staged (and so never deleted) its copy.
        ctx.backgroundScope.launch {
            AppleManagedImportFiles.clear()
        }
    }

    private var watchtowerStarted = false

    fun startWatchtower() {
        if (ctx.runtime != KeyVaultRuntime.APP) return
        if (watchtowerStarted) return
        watchtowerStarted = true
        // AppWorker only starts synchronization. Watchtower is a separate worker
        // which maintains the alert records consumed by the dashboard.
        ctx.koin.get<WatchtowerSyncer>()
            .start(ctx.backgroundScope, lifecycleStateFlow)
    }

    private var backupSchedulerStarted = false

    fun startAutomaticBackups() {
        if (ctx.runtime != KeyVaultRuntime.APP) return
        if (backupSchedulerStarted) return
        backupSchedulerStarted = true
        ctx.koin.get<com.mahdiwafy.keyvault.common.service.backup.BackupSchedulerWorker>()
            .start(ctx.backgroundScope, lifecycleStateFlow)
    }

    private fun startVaultPersist() {
        ctx.backgroundScope.launch {
            vaultSessionPersister.run()
        }
    }

    private fun startVaultSessionLocker() {
        startAppleSessionLifetime(ctx.backgroundScope, lifecycleStateFlow, vaultSessionLocker)
    }

    fun setScenePhase(phase: KeyVaultScenePhase) {
        sceneLifecycle.setPhase(phase)
    }

    /** Terminal teardown for an extension request, completed before returning credentials. */
    suspend fun closeAutofillSession() = kotlinx.coroutines.withContext(kotlinx.coroutines.NonCancellable) {
        setScenePhase(KeyVaultScenePhase.BACKGROUND)
        val job = ctx.scope.coroutineContext[kotlinx.coroutines.Job]
        job?.cancel()
        job?.join()
        kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) {
            clearVaultSession(LockReason.LOCK, TextHolder.Res(Res.string.lock_reason_manually)).bind()
        }
    }

    fun observeStatus(
        onChange: (KeyVaultVaultStatus) -> Unit,
    ): KeyVaultCancellable {
        val job = ctx.scope.launch {
            ctx.unlockUseCase()
                .map { it.toStatus() }
                .collect { onChange(it) }
        }
        return KeyVaultCancellable(job)
    }

    fun lockVault() {
        val reason = TextHolder.Res(Res.string.lock_reason_manually)
        clearVaultSession(LockReason.LOCK, reason)
            .launchIn(ctx.scope)
    }

    /** Queues a sync of every account; the sync worker reports progress through the observed sync status. */
    fun syncVault() {
        ctx.scope.launch {
            // Sync dependencies belong to the unlocked session, not the app DI.
            // Resolve on every invocation so a relock never retains the old vault.
            val state = ctx.currentState() as? VaultState.Main ?: return@launch
            val queueSyncAll = state.sessionKoin.get<QueueSyncAll>()
            queueSyncAll().bind()
        }
    }
}

internal fun KeyVaultScenePhase.toLifecycleState(): LeLifecycleState = when (this) {
    KeyVaultScenePhase.ACTIVE -> LeLifecycleState.RESUMED
    KeyVaultScenePhase.INACTIVE -> LeLifecycleState.STARTED
    KeyVaultScenePhase.BACKGROUND -> LeLifecycleState.CREATED
}

private fun startLocaleApplier(ctx: CoreContext) {
    // Serialize with AppLocalization's MainActor preference updates: a
    // background write must not restore an old override during system reset.
    ctx.scope.launch {
        val getLocale: GetLocale = ctx.koin.get()
        getLocale().collect { locale ->
            val defaults = NSUserDefaults.standardUserDefaults
            if (locale == null) {
                defaults.removeObjectForKey("AppleLanguages")
            } else {
                defaults.setObject(listOf(locale), forKey = "AppleLanguages")
            }
        }
    }
}
