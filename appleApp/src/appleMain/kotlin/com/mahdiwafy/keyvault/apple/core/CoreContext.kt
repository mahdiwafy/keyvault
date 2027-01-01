package com.mahdiwafy.keyvault.apple.core

import com.mahdiwafy.keyvault.appleKoinModules
import com.mahdiwafy.keyvault.common.model.VaultState
import com.mahdiwafy.keyvault.common.service.vault.KeyReadWriteRepository
import com.mahdiwafy.keyvault.common.usecase.GetVaultSession
import com.mahdiwafy.keyvault.common.usecase.ShowMessage
import com.mahdiwafy.keyvault.common.usecase.impl.GetVaultSessionImpl
import com.mahdiwafy.keyvault.common.usecase.impl.windowCoroutineExceptionHandler
import com.mahdiwafy.keyvault.common.usecase.impl.UnlockUseCaseImpl
import com.mahdiwafy.keyvault.platform.AppleSessionMode
import com.mahdiwafy.keyvault.common.usecase.UnlockUseCase
import com.mahdiwafy.keyvault.common.usecase.Fido2UnlockAvailability
import com.mahdiwafy.keyvault.common.usecase.YubiKeyUnlockAvailability
import com.mahdiwafy.keyvault.apple.KeyVaultCore
import com.mahdiwafy.keyvault.feature.navigation.state.ScreenAppearance
import com.mahdiwafy.keyvault.util.foundation.crypto.ensurePlatformCryptoReady
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.conflate
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.job
import kotlinx.coroutines.launch
import kotlinx.coroutines.plus
import kotlinx.coroutines.withContext
import org.koin.core.Koin
import org.koin.core.module.Module
import org.koin.dsl.koinApplication
import org.koin.dsl.module
import com.mahdiwafy.keyvault.common.service.session.VaultSessionLocker

/**
 * Shared kernel of the Apple bridge (macOS + iOS): the DI graph, the two coroutine scopes and the observer
 * plumbing that enforces the threading contract. Producer pipelines run on [backgroundScope]; snapshot
 * delivery and the Swift-facing handler maps hop back to the main thread through [publishOnMain]. Every
 * controller behind [KeyVaultCore] routes its work through these helpers, so the contract lives in one place.
 */
internal class CoreContext(
    val runtime: KeyVaultRuntime = KeyVaultRuntime.APP,
) {
    // Fire-and-forget work (`putX(value).launchIn(scope)`, observer pipelines) must
    // not take the app down when it fails: report it the way the Compose apps'
    // window scope does. [backgroundScope] inherits the handler.
    val scope = CoroutineScope(
        SupervisorJob() +
            Dispatchers.Main +
            windowCoroutineExceptionHandler { koin.get<ShowMessage>() },
    )

    val koin: Koin = run {
        // Load the native crypto backend (and fail closed on an incompatible
        // runtime) before anything can resolve a crypto service. The Compose
        // apps do this in their own entry points — `BaseApp` on Android, `main`
        // on desktop — and this is the single startup path of both Apple apps.
        ensurePlatformCryptoReady()
        koinApplication {
            // The kernel module replaces the common session locker (and, in the
            // AutoFill extension, the session and unlock use cases) with instances
            // bound to this kernel's [scope]. `IosKoinGraphTest` validates the
            // override-free platform graph.
            allowOverride(true)
            modules(appleKoinModules() + appleKernelModule(runtime, scope))
        }.koin
    }

    /**
     * The same supervisor job as [scope] on [Dispatchers.Default], so the headless producers' flow machinery
     * (search, sorting, filtering, counters) stays off the main thread — matching the Default-dispatcher
     * scope the Compose `FlowHolderViewModel` gives the same producers.
     */
    val backgroundScope = scope + Dispatchers.Default

    /** A session can cancel its remaining observers together without retaining cancelled handles. */
    fun newObserverScope(): CoroutineScope =
        backgroundScope + SupervisorJob(backgroundScope.coroutineContext.job)

    val unlockUseCase: UnlockUseCase by lazy { koin.get() }

    /**
     * Mirrors the effective SwiftUI appearance so headless producers that read the screen appearance
     * (the attachment preview's syntax highlighting) pick the matching palette.
     */
    val interfaceAppearance = MutableStateFlow(ScreenAppearance.Light)

    /**
     * Runs on [backgroundScope]. The pipeline must route its `onChange` callbacks — and any handler-map side
     * effects the Swift-facing `invoke*` methods read — through [publishOnMain], which keeps that state
     * main-confined.
     */
    fun launchObserver(
        block: suspend CoroutineScope.() -> Unit,
    ): KeyVaultCancellable {
        val job = backgroundScope.launch(block = block)
        return KeyVaultCancellable(job)
    }

    /**
     * The final stage of an observer pipeline: snapshot delivery plus the handler-map mutations, which must
     * stay main-confined because Swift reads them from main-thread calls.
     */
    suspend fun <T> publishOnMain(
        block: suspend CoroutineScope.() -> T,
    ): T = withContext(Dispatchers.Main, block)

    /** The current settled vault state, skipping the transient [VaultState.Loading]. */
    suspend fun currentState(): VaultState =
        unlockUseCase().first { it !is VaultState.Loading }

    suspend fun awaitMain(): VaultState.Main =
        unlockUseCase().first { it is VaultState.Main } as VaultState.Main

    /**
     * While the vault is unlocked, runs [block] in a child scope (cancelled, and [block] re-run, on every
     * vault-state change); otherwise runs [onLocked] on the main thread — reset the screen's `latest*` /
     * handler-map fields there and emit the empty snapshot. [onTeardown] runs on the main thread once the
     * observer stops, cancellation included.
     */
    fun launchSessionObserver(
        onLocked: suspend () -> Unit,
        onTeardown: (suspend () -> Unit)? = null,
        block: suspend CoroutineScope.(VaultState.Main) -> Unit,
    ): KeyVaultCancellable = launchObserver {
        try {
            unlockUseCase().collectLatest { state ->
                if (state is VaultState.Main) {
                    coroutineScope {
                        block(state)
                    }
                } else {
                    publishOnMain {
                        onLocked()
                    }
                }
            }
        } finally {
            if (onTeardown != null) {
                // The main hop must survive the cancelled job.
                withContext(NonCancellable + Dispatchers.Main) {
                    onTeardown()
                }
            }
        }
    }
}

// Top-level: Koin compile safety cannot follow a module built by a member call (KOIN-W003).
private fun appleKernelModule(
    runtime: KeyVaultRuntime,
    kernelScope: CoroutineScope,
): Module = module {
    single<AppleSessionMode> {
        when (runtime) {
            KeyVaultRuntime.APP -> AppleSessionMode.APP
            KeyVaultRuntime.AUTOFILL -> AppleSessionMode.AUTOFILL
        }
    }
    // Extension graphs are disposable. Do not retain their session locker
    // in GlobalScope after a credential request has completed.
    single<VaultSessionLocker> {
        VaultSessionLocker(
            getVaultLockAfterTimeout = get(),
            clearVaultSession = get(),
            scope = kernelScope,
        )
    }
    if (runtime == KeyVaultRuntime.AUTOFILL) {
        // Honor the desktop prompt preference without attempting USB discovery in AutoFill.
        single<Fido2UnlockAvailability> { Fido2UnlockAvailability { false } }
        single<YubiKeyUnlockAvailability> { YubiKeyUnlockAvailability { false } }
        single<GetVaultSession> {
            GetVaultSessionImpl(
                sessionFactory = get(),
                sessionReadWriteRepository = get(),
                keyReadWriteRepository = get(),
                scope = kernelScope,
            )
        }
        single<UnlockUseCase> {
            UnlockUseCaseImpl(
                sessionFactory = get(),
                vaultDatabaseSessionAccess = get(),
                biometricStatusUseCase = get(),
                biometricKeyRepository = get(),
                getVaultSession = get(),
                putVaultSession = get(),
                disableBiometric = get(),
                logRepository = get(),
                keyReadWriteRepository = get(),
                sessionMetadataReadWriteRepository = get(),
                getBiometricRequireConfirmation = get(),
                getBiometricRemainingDuration = get(),
                biometricKeyEncryptUseCase = get(),
                decryptBiometricKeyUseCase = get(),
                authConfirmMasterKeyUseCase = get(),
                generateMasterHashUseCase = get(),
                authGenerateMasterKeyUseCase = get(),
                rewrapMasterKeyUseCase = get(),
                cryptoGenerator = get(),
                cipherEncryptor = get(),
                desktopAutoUnlock = getOrNull(),
                yubiKeyUnlockAvailability = get(),
                fido2UnlockAvailability = get(),
                fido2UnlockService = get(),
                base64Service = get(),
                pinUnlockService = get(),
                scope = kernelScope,
            )
        }
        // Never restore the app's persisted master key into an extension request.
        // Password or biometric verification must happen in the presented UI.
        single<KeyReadWriteRepository> {
            AutofillSessionRepository()
        }
    }
}

/**
 * Terminal operator for observer pipelines: conflates the upstream — a burst of
 * emissions while a main-thread hop is in flight collapses into the latest value
 * — and runs [publish] on the main thread. [publish] is the main-confined stage:
 * the `latest*` / handler-map assignments plus the `onChange` delivery. Keep
 * heavy snapshot building upstream (in a `map` stage, or a plain `collect` body
 * before a [CoreContext.publishOnMain] tail) so it stays off the main thread.
 */
internal suspend fun <T> Flow<T>.collectOnMain(
    publish: suspend (T) -> Unit,
) = conflate().collect { value ->
    withContext(Dispatchers.Main) { publish(value) }
}
