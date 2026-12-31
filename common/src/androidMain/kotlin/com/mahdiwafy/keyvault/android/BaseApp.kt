package com.mahdiwafy.keyvault.android

import android.app.Application
import android.content.Context
import androidx.lifecycle.ProcessLifecycleOwner
import androidx.lifecycle.lifecycleScope
import com.mahdiwafy.keyvault.android.util.bindBlock
import com.mahdiwafy.keyvault.common.AppWorker
import com.mahdiwafy.keyvault.common.io.attempt
import com.mahdiwafy.keyvault.common.io.launchIn
import com.mahdiwafy.keyvault.common.model.LockReason
import com.mahdiwafy.keyvault.common.model.MasterSession
import com.mahdiwafy.keyvault.common.model.Screen
import com.mahdiwafy.keyvault.common.service.power.PowerService
import com.mahdiwafy.keyvault.common.service.session.VaultSessionLocker
import com.mahdiwafy.keyvault.common.service.session.VaultSessionPersister
import com.mahdiwafy.keyvault.common.usecase.ClearVaultSession
import com.mahdiwafy.keyvault.common.usecase.GetVaultLockAfterScreenOff
import com.mahdiwafy.keyvault.common.usecase.GetVaultSession
import com.mahdiwafy.keyvault.common.usecase.PutVaultSession
import com.mahdiwafy.keyvault.common.worker.WorkerRegistry
import com.mahdiwafy.keyvault.common.worker.Wrker
import com.mahdiwafy.keyvault.di.KeyVaultKoinOwner
import com.mahdiwafy.keyvault.feature.localization.TextHolder
import com.mahdiwafy.keyvault.platform.lifecycle.toCommon
import com.mahdiwafy.keyvault.res.Res
import com.mahdiwafy.keyvault.res.lock_reason_screen_off
import com.mahdiwafy.keyvault.util.foundation.crypto.ensurePlatformCryptoReady
import kotlin.getValue
import kotlin.time.Clock
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.mapNotNull
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.shareIn
import kotlinx.coroutines.launch
import org.koin.core.qualifier.named

abstract class BaseApp : Application(), KeyVaultKoinOwner {
    abstract val koinApplication: org.koin.core.KoinApplication

    final override val koin: org.koin.core.Koin
        get() = koinApplication.koin

    companion object {
        var context: Context? = null
    }

    init {
        ensurePlatformCryptoReady()
    }

    override fun attachBaseContext(base: Context) {
        context = base
        super.attachBaseContext(base)
    }
}

fun <T> T.installWorkers() where T : BaseApp, T : KeyVaultKoinOwner {
    val processLifecycleOwner = ProcessLifecycleOwner.get()
    val processLifecycle = processLifecycleOwner.lifecycle
    val processLifecycleFlow = processLifecycle
        .currentStateFlow
        // Convert to platform-agnostic
        // lifecycle state.
        .map { state ->
            state.toCommon()
        }

    // App worker
    val appWorker: AppWorker by lazy { koin.get(qualifier = named(AppWorker.Feature.SYNC)) }
    processLifecycleOwner.lifecycleScope.launch {
        appWorker.launch(this, processLifecycleFlow)
    }

    // All workers
    val workers = koin.get<WorkerRegistry>().values
    workers.forEach {
        ProcessLifecycleOwner.get().bindBlock {
            coroutineScope {
                it.start(this, processLifecycleFlow)
            }
        }
    }
}

fun <T> T.installVaultLock() where T : BaseApp, T : KeyVaultKoinOwner {
    val getVaultSession: GetVaultSession by lazy { koin.get() }
    val clearVaultSession: ClearVaultSession by lazy { koin.get() }

    // screen lock
    val getVaultLockAfterScreenOff: GetVaultLockAfterScreenOff by lazy { koin.get() }
    val powerService: PowerService by lazy { koin.get() }
    ProcessLifecycleOwner.get().lifecycleScope.launch {
        val screenFlow = powerService
            .getScreenState()
            .map { screen ->
                val instant = Clock.System.now()
                instant to screen
            }
            .shareIn(this, SharingStarted.Eagerly, replay = 1)
        getVaultLockAfterScreenOff()
            .flatMapLatest { screenLock ->
                if (screenLock) {
                    getVaultSession()
                } else {
                    val emptyVaultSession = MasterSession.Empty()
                    flowOf(emptyVaultSession)
                }
            }
            .map { session ->
                when (session) {
                    is MasterSession.Key -> true
                    is MasterSession.Empty -> false
                }
            }
            .distinctUntilChanged()
            .map { sessionExists ->
                val instant = Clock.System.now()
                instant to sessionExists
            }
            .flatMapLatest { (sessionTimestamp, sessionExists) ->
                if (sessionExists) {
                    return@flatMapLatest screenFlow
                        .mapNotNull { (screenTimestamp, screen) ->
                            screen
                                .takeIf { screenTimestamp > sessionTimestamp }
                        }
                }

                emptyFlow()
            }
            .filter { it is Screen.Off }
            .onEach {
                val lockReason = TextHolder.Res(Res.string.lock_reason_screen_off)
                clearVaultSession(LockReason.TIMEOUT, lockReason)
                    .attempt()
                    .launchIn(this)
            }
            .launchIn(this)
    }
}

fun <T> T.installVaultKeepAlive() where T : BaseApp, T : KeyVaultKoinOwner {
    val vaultSessionLocker: VaultSessionLocker by lazy { koin.get() }
    ProcessLifecycleOwner.get().bindBlock {
        vaultSessionLocker.keepAlive()
    }
}

fun <T> T.installVaultPersistedSession() where T : BaseApp, T : KeyVaultKoinOwner {
    val vaultSessionPersister: VaultSessionPersister by lazy { koin.get() }
    ProcessLifecycleOwner.get().bindBlock {
        vaultSessionPersister.run()
    }
}
