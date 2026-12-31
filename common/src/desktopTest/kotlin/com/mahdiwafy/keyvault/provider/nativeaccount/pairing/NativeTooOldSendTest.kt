package com.mahdiwafy.keyvault.provider.nativeaccount.pairing

import com.mahdiwafy.keyvault.feature.nativeaccount.codec.Bundle
import com.mahdiwafy.keyvault.feature.nativeaccount.codec.MessageBytes
import com.mahdiwafy.keyvault.provider.keyvault.session.realTime
import com.mahdiwafy.keyvault.provider.nativeaccount.noteRow
import com.mahdiwafy.keyvault.provider.nativeaccount.save.NativeChange
import com.mahdiwafy.keyvault.provider.nativeaccount.sync.HeldWriteStream
import com.mahdiwafy.keyvault.provider.nativeaccount.sync.MemoryLink
import com.mahdiwafy.keyvault.provider.nativeaccount.sync.NativeSessionEnd
import com.mahdiwafy.keyvault.provider.nativeaccount.sync.RunningLink
import com.mahdiwafy.keyvault.provider.nativeaccount.sync.SyncDevice
import com.mahdiwafy.keyvault.provider.nativeaccount.sync.awaitQuiet
import com.mahdiwafy.keyvault.provider.nativeaccount.sync.firstDevice
import com.mahdiwafy.keyvault.provider.nativeaccount.sync.laterBuildSettings
import com.mahdiwafy.keyvault.provider.nativeaccount.sync.pairDevice
import com.mahdiwafy.keyvault.provider.nativeaccount.sync.settle
import com.mahdiwafy.keyvault.provider.nativeaccount.sync.takeByHand
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import java.util.concurrent.atomic.AtomicLong
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * A `settings` that puts this build below the account's minimum acts on
 * what is under way as a removal does: the writer of a pairing's message that carries what the
 * account holds is cancelled, and so are frames a session gave its writer, in a private account
 * too. Nothing of them goes once the statement was taken.
 */
class NativeTooOldSendTest {
    private val a = firstDevice("A")
    private val b = pairDevice(a, "B")

    private fun messages() = listOf(
        MessageBytes(1, ByteArray(MESSAGE_SIZE) { 1 }),
        MessageBytes(1, ByteArray(MESSAGE_SIZE) { 2 }),
    )

    /** [a] takes a `settings` of its own later build, which raises the minimum to 2. */
    private fun SyncDevice.raisesTheMinimum() {
        takeByHand(this, this, Bundle(statements = listOf(laterBuildSettings(2uL))))
        check(locked { store().isBelowMinimum() })
    }

    @Test
    fun `a settings taken while message 3 of adding a device is held cancels it - nothing goes`() = runBlocking {
        val guard = NativePairingGuard(a.accountId).apply { watch(device = b.device) }
        val stop = a.sessions.addKeptListener(guard)
        val link = MemoryLink(counter = AtomicLong())
        val held = HeldWriteStream(link.a, nonCancellable = false).apply { hold() }
        try {
            val wire = NativePairingWire(held, idleMs = WAIT_MILLIS)
            val sending = async(Dispatchers.Default) { guard.send(wire, messages()) }
            withTimeout(WAIT_MILLIS) { held.held.first { it > 0 } }
            a.raisesTheMinimum()
            assertTrue(guard.tooOld)
            held.release()
            assertFalse(withTimeout(WAIT_MILLIS) { sending.await() })
            assertEquals(0L, link.a.written.get(), "A frame of message 3 went after the minimum rose.")
        } finally {
            held.release()
            stop()
        }
    }

    @Test
    fun `a settings taken while message 3 of an invitation is held cancels it - nothing goes`() = runBlocking {
        val person = a.locked { a.store().person }
        val guard = NativePairingGuard(a.accountId).apply { watch(device = a.device, person = person) }
        val stop = a.sessions.addKeptListener(guard)
        val link = MemoryLink(counter = AtomicLong())
        val held = HeldWriteStream(link.a, nonCancellable = false).apply { hold() }
        try {
            val wire = NativePairingWire(held, idleMs = WAIT_MILLIS)
            val sending = async(Dispatchers.Default) { guard.send(wire, messages()) { register -> register() } }
            withTimeout(WAIT_MILLIS) { held.held.first { it > 0 } }
            a.raisesTheMinimum()
            assertTrue(guard.tooOld)
            held.release()
            assertFalse(withTimeout(WAIT_MILLIS) { sending.await() })
            assertEquals(0L, link.a.written.get(), "A frame of message 3 went after the minimum rose.")
        } finally {
            held.release()
            stop()
        }
    }

    @Test
    fun `a settings taken while a private account's session holds frames in its writer drops them`() = realTime {
        settle(listOf(a, b))
        val counter = AtomicLong()
        val link = MemoryLink(counter = counter)
        val held = HeldWriteStream(link.a, nonCancellable = false)
        val running = RunningLink(a, b, link)
        running.jobs += launch { running.ends[a.name] = a.sessions.run(a.accountId, b.device, held) }
        running.jobs += launch { running.ends[b.name] = b.sessions.run(b.accountId, a.device, link.b) }
        try {
            awaitQuiet(counter, running)
            held.hold()
            a.saved(NativeChange.NewItem(noteRow("Held in the write")))
            withTimeout(WAIT_MILLIS) { held.held.first { it > 0 } }
            val before = link.a.written.get()
            a.raisesTheMinimum()
            val atReturn = link.a.written.get()
            assertEquals(before, atReturn)
            held.release()
            awaitQuiet(counter)
            assertEquals(atReturn, link.a.written.get(), "A wrote to the stream after the minimum rose.")
            withTimeout(WAIT_MILLIS) { running.jobs.first().join() }
            assertEquals(NativeSessionEnd.Restated, running.ends[a.name])
        } finally {
            held.release()
            running.jobs.forEach { it.cancelAndJoin() }
        }
    }

    private companion object {
        const val MESSAGE_SIZE = 64
        const val WAIT_MILLIS = 30_000L
    }
}
