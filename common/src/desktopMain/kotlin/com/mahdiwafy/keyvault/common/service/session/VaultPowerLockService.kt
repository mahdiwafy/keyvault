package com.mahdiwafy.keyvault.common.service.session

import com.mahdiwafy.keyvault.autotype.DesktopPowerEvent
import com.mahdiwafy.keyvault.autotype.DesktopPowerRegistrationResult
import com.mahdiwafy.keyvault.autotype.registerDesktopPowerEvents
import com.mahdiwafy.keyvault.common.io.bind
import com.mahdiwafy.keyvault.common.model.LockReason
import com.mahdiwafy.keyvault.common.model.MasterSession
import com.mahdiwafy.keyvault.common.model.ToastMessage
import com.mahdiwafy.keyvault.common.service.vault.SessionReadWriteRepository
import com.mahdiwafy.keyvault.common.usecase.ClearVaultSession
import com.mahdiwafy.keyvault.common.usecase.GetVaultLockAfterScreenOff
import com.mahdiwafy.keyvault.common.usecase.ShowMessage
import com.mahdiwafy.keyvault.feature.localization.TextHolder
import com.mahdiwafy.keyvault.platform.CurrentPlatform
import com.mahdiwafy.keyvault.platform.Platform
import com.mahdiwafy.keyvault.platform.recordException
import com.mahdiwafy.keyvault.platform.recordLog
import com.mahdiwafy.keyvault.res.Res
import com.mahdiwafy.keyvault.res.error_failed_power_lock_start
import com.mahdiwafy.keyvault.res.lock_reason_screen_off
import com.mahdiwafy.keyvault.res.lock_reason_session_inactive
import com.mahdiwafy.keyvault.res.lock_reason_system_sleep
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.jetbrains.compose.resources.getString
import java.lang.ref.WeakReference
import java.util.concurrent.atomic.AtomicBoolean

class VaultPowerLockService(
    private val getVaultLockAfterScreenOff: GetVaultLockAfterScreenOff,
    private val sessionRepository: SessionReadWriteRepository,
    private val clearVaultSession: ClearVaultSession,
    private val showMessage: ShowMessage,
    private val platform: Platform = CurrentPlatform,
    private val register: ((DesktopPowerEvent) -> Unit, (Throwable) -> Unit) -> DesktopPowerRegistrationResult =
        ::registerDesktopPowerEvents,
) {
    suspend fun run(): Unit = coroutineScope {
        if (platform !is Platform.Desktop.MacOS && platform !is Platform.Desktop.Windows) return@coroutineScope

        // Resource reads and preference initialization happen before installing
        // the callback. Its lock path only reads memory and replaces the session.
        val displayReason = TextHolder.Value(getString(Res.string.lock_reason_screen_off))
        val sleepReason = TextHolder.Value(getString(Res.string.lock_reason_system_sleep))
        val sessionReason = TextHolder.Value(getString(Res.string.lock_reason_session_inactive))
        val failureMessage = getString(Res.string.error_failed_power_lock_start)
        val enabled = getVaultLockAfterScreenOff().stateIn(this)
        val handler = VaultPowerLockHandler(
            isEnabled = enabled::value,
            // Read the repository directly: GetVaultSession's shared replay cache
            // may still contain the old unlocked session immediately after a lock.
            getSession = { sessionRepository.get().first() },
            clearVaultSession = clearVaultSession,
            displayReason = displayReason,
            sleepReason = sleepReason,
            sessionReason = sessionReason,
            onError = ::recordPowerLockFailure,
        )
        val result = register(handler::onEvent, ::recordPowerLockFailure)
        val registration = when (result) {
            is DesktopPowerRegistrationResult.Success -> result.registration
            is DesktopPowerRegistrationResult.Failure -> {
                recordLog("Vault power lock registration failed: ${result.reason}.")
                result.cause?.let(::recordPowerLockFailure)
                showMessage.copy(ToastMessage(type = ToastMessage.Type.ERROR, title = failureMessage))
                null
            }
        }
        try {
            awaitCancellation()
        } finally {
            handler.stop()
            if (registration != null && !registration.unregister()) {
                recordLog("Vault power lock unregistration failed.")
            }
        }
    }
}

private fun recordPowerLockFailure(error: Throwable) {
    recordLog("Vault power lock failed: ${error::class.simpleName}.")
    recordException(error)
}

internal class VaultPowerLockHandler(
    private val isEnabled: () -> Boolean,
    private val getSession: suspend () -> MasterSession?,
    private val clearVaultSession: ClearVaultSession,
    private val displayReason: TextHolder,
    private val sleepReason: TextHolder,
    private val sessionReason: TextHolder,
    private val onError: (Throwable) -> Unit,
    private val timeoutMillis: Long = 1_000L,
) {
    /** A lock attempt that failed and may be retried on the next wake. */
    private class Pending(
        session: MasterSession.Key,
        val reason: TextHolder,
    ) {
        // A failed lock must not keep an otherwise discarded master key alive.
        val session = WeakReference(session)
    }

    private val stopped = AtomicBoolean(false)
    private var pending: Pending? = null

    fun stop() {
        stopped.set(true)
    }

    // Called from the native power notification thread: no failure of the lock attempt
    // may escape into it, so every throwable is handed to the error handler instead.
    @Suppress("TooGenericExceptionCaught")
    @Synchronized
    fun onEvent(event: DesktopPowerEvent) {
        if (stopped.get()) return
        try {
            runBlocking {
                withTimeout(timeoutMillis) {
                    val session = if (isEnabled()) getSession() as? MasterSession.Key else null
                    if (session == null) {
                        pending = null
                        return@withTimeout
                    }
                    val reason = when (event) {
                        DesktopPowerEvent.DisplaySleep -> displayReason
                        DesktopPowerEvent.SystemSleep -> sleepReason
                        DesktopPowerEvent.SessionInactive -> sessionReason
                        DesktopPowerEvent.DisplayWake,
                        DesktopPowerEvent.SystemWake,
                        DesktopPowerEvent.SessionActive,
                        -> {
                            // Retry a failed lock only against the session it targeted.
                            val retry = pending?.takeIf { it.session.get() === session }
                            pending = null
                            retry?.reason ?: return@withTimeout
                        }
                    }
                    pending = Pending(session, reason)
                    clearVaultSession(LockReason.TIMEOUT, reason).bind()
                    pending = null
                }
            }
        } catch (e: Throwable) {
            runCatching { onError(e) }
        }
    }
}
