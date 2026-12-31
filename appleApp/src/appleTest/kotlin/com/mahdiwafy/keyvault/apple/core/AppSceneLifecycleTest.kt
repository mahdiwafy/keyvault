package com.mahdiwafy.keyvault.apple.core

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.model.LockReason
import com.mahdiwafy.keyvault.common.service.session.VaultSessionLocker
import com.mahdiwafy.keyvault.common.usecase.ClearVaultSession
import com.mahdiwafy.keyvault.common.usecase.GetVaultLockAfterTimeout
import com.mahdiwafy.keyvault.feature.localization.TextHolder
import com.mahdiwafy.keyvault.platform.lifecycle.LeLifecycleState
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Duration.Companion.seconds

@OptIn(ExperimentalCoroutinesApi::class)
class AppSceneLifecycleTest {
    @Test
    fun biometricSheetDoesNotRefreshOrRestartUnlock() {
        var refreshes = 0
        val lifecycle = AppSceneLifecycle(KeyVaultScenePhase.ACTIVE) { refreshes++ }
        lifecycle.setPhase(KeyVaultScenePhase.INACTIVE)
        assertEquals(LeLifecycleState.STARTED, lifecycle.state.value)
        lifecycle.setPhase(KeyVaultScenePhase.ACTIVE)
        assertEquals(0, refreshes)
        lifecycle.setPhase(KeyVaultScenePhase.BACKGROUND)
        lifecycle.setPhase(KeyVaultScenePhase.INACTIVE)
        lifecycle.setPhase(KeyVaultScenePhase.ACTIVE)
        lifecycle.setPhase(KeyVaultScenePhase.ACTIVE)
        assertEquals(1, refreshes)
    }

    @Test
    fun headlessStartupAndWindowTransitionsDriveTheRealLockTimer() = runTest {
        val locks = mutableListOf<LockReason>()
        val lifecycle = AppSceneLifecycle(KeyVaultScenePhase.BACKGROUND) {}
        val locker = VaultSessionLocker(
            getVaultLockAfterTimeout = object : GetVaultLockAfterTimeout {
                override fun invoke() = flowOf(10.seconds)
            },
            clearVaultSession = object : ClearVaultSession {
                override fun invoke(reason: LockReason, text: TextHolder): IO<Unit> = { locks += reason }
            },
            scope = backgroundScope,
        )
        val lifetime = startAppleSessionLifetime(backgroundScope, lifecycle.state, locker)
        runCurrent()
        assertEquals(LeLifecycleState.CREATED, lifecycle.state.value)
        advanceTimeBy(11.seconds)
        runCurrent()
        assertEquals(listOf(LockReason.TIMEOUT), locks)
        locks.clear()

        lifecycle.setPhase(KeyVaultScenePhase.ACTIVE)
        runCurrent()
        advanceTimeBy(30.seconds)
        assertEquals(emptyList(), locks)
        lifecycle.setPhase(KeyVaultScenePhase.INACTIVE)
        runCurrent()
        advanceTimeBy(500)
        lifecycle.setPhase(KeyVaultScenePhase.ACTIVE)
        runCurrent()
        advanceTimeBy(30.seconds)
        assertEquals(emptyList(), locks)

        lifetime.cancelAndJoin()
        advanceTimeBy(11.seconds)
        runCurrent()
        assertEquals(listOf(LockReason.TIMEOUT), locks)
    }

    @Test
    fun foregroundStartupDoesNotLockBeforeTheFirstWindowLeaves() = runTest {
        val locks = mutableListOf<LockReason>()
        // A user launch that shows its main window; the window has not opened yet.
        val lifecycle = AppSceneLifecycle(KeyVaultScenePhase.ACTIVE) {}
        val locker = VaultSessionLocker(
            getVaultLockAfterTimeout = object : GetVaultLockAfterTimeout {
                override fun invoke() = flowOf(0.seconds)
            },
            clearVaultSession = object : ClearVaultSession {
                override fun invoke(reason: LockReason, text: TextHolder): IO<Unit> = { locks += reason }
            },
            scope = backgroundScope,
        )
        startAppleSessionLifetime(backgroundScope, lifecycle.state, locker)
        runCurrent()
        // A slow cold start: well past the locker's debounce.
        advanceTimeBy(30.seconds)
        runCurrent()
        assertEquals(emptyList(), locks)

        lifecycle.setPhase(KeyVaultScenePhase.BACKGROUND)
        runCurrent()
        advanceTimeBy(2.seconds)
        runCurrent()
        assertEquals(listOf(LockReason.TIMEOUT), locks)
    }
}
