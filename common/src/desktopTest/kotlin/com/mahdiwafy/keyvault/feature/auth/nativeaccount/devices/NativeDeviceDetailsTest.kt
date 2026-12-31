package com.mahdiwafy.keyvault.feature.auth.nativeaccount.devices

import com.mahdiwafy.keyvault.copy.DateFormatterJvm
import com.mahdiwafy.keyvault.feature.auth.nativeaccount.NativeFakeScreen
import com.mahdiwafy.keyvault.feature.auth.nativeaccount.peopleQuery
import com.mahdiwafy.keyvault.feature.auth.nativeaccount.smallShare
import com.mahdiwafy.keyvault.feature.nativeaccount.write.RemovalTarget
import com.mahdiwafy.keyvault.platform.LeContext
import com.mahdiwafy.keyvault.provider.nativeaccount.people.NativeDevicePresence
import com.mahdiwafy.keyvault.provider.nativeaccount.people.NativePeerPresence
import com.mahdiwafy.keyvault.provider.nativeaccount.share.hostRemove
import com.mahdiwafy.keyvault.provider.nativeaccount.share.person
import com.mahdiwafy.keyvault.provider.nativeaccount.sync.NativeOutboxWait
import com.mahdiwafy.keyvault.provider.nativeaccount.sync.NativePeers
import com.mahdiwafy.keyvault.provider.nativeaccount.sync.NativeSyncSnapshot
import com.mahdiwafy.keyvault.provider.nativeaccount.sync.firstDevice
import com.mahdiwafy.keyvault.provider.nativeaccount.sync.pairDevice
import com.mahdiwafy.keyvault.res.Res
import com.mahdiwafy.keyvault.res.native_device_first_seen
import com.mahdiwafy.keyvault.res.native_device_formats
import com.mahdiwafy.keyvault.res.native_device_last_contact
import com.mahdiwafy.keyvault.res.native_device_profiles
import com.mahdiwafy.keyvault.res.native_device_removal_received
import com.mahdiwafy.keyvault.res.native_sync_sending_section_title
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.take
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.days
import kotlin.time.Duration.Companion.seconds

class NativeDeviceDetailsTest {
    private val dates = DateFormatterJvm(LeContext())

    @Test
    fun peerShowsLocalReceiptLastContactAndOnlyItsOwnQueue() = runBlocking {
        val host = firstDevice()
        val peer = pairDevice(host, "B", label = "Tablet", platform = "android")
        val record = assertNotNull(host.peopleQuery().deviceRecord(host.accountId, peer.device).first())
        val met = host.now + 1.days
        val snapshot = NativeSyncSnapshot(
            presence = mapOf(peer.device to NativePeerPresence(connected = true, lastMet = met)),
            outbox = listOf(NativeOutboxWait(host.device, 12, host.now), NativeOutboxWait(peer.device, 3, met)),
        )
        val screen = NativeFakeScreen()
        try {
            val state = screen.create().nativeDeviceDetailsState(record, snapshot, NativePeers.Capabilities(), dates)
            assertEquals("Tablet", state.name)
            assertEquals("android", state.platform)
            assertEquals("native_device_connected", state.status)
            assertTrue(state.compatibility.isEmpty())
            val history = state.history.associate { it.title to it.value }
            assertEquals(dates.formatDateTime(host.now), history[Res.string.native_device_first_seen])
            assertEquals(dates.formatDateTime(met), history[Res.string.native_device_last_contact])
            val queue = state.history.single { it.title == Res.string.native_sync_sending_section_title }
            assertTrue(assertNotNull(queue.count).contains("changes_plural:3"))
            assertTrue(queue.value.contains(dates.formatDateTime(met)))
            state.copyId()
            assertEquals(peer.device.toString(), screen.copied.single())
            assertEquals(false, screen.concealed.single())
        } finally {
            screen.scope.cancel()
        }
    }

    @Test
    fun guestCutUpdatesOpenDetailsAndSuppressesStaleConnectionAndQueue() = runBlocking {
        val share = smallShare()
        val host = share.host
        val ann = share.ann
        val removedAt = host.now + 1.days
        val records = withTimeout(10.seconds) {
            host.peopleQuery().deviceRecord(host.accountId, ann.device).take(2).onEach {
                if (it?.device?.active == true) {
                    host.now = removedAt
                    host.hostRemove(RemovalTarget.DeviceCut(ann.device))
                }
            }.toList()
        }
        val record = assertNotNull(records.last())
        assertEquals(ann.person, record.person.id)
        assertEquals(host.person, record.removal?.by)
        assertEquals(removedAt, record.removal?.at)
        val screen = NativeFakeScreen()
        try {
            val snapshot = NativeSyncSnapshot(
                presence = mapOf(ann.device to NativePeerPresence(connected = true, lastMet = host.now)),
                outbox = listOf(NativeOutboxWait(ann.device, 12, host.now)),
            )
            val state = screen.create().nativeDeviceDetailsState(record, snapshot, NativePeers.Capabilities(), dates)
            assertEquals("native_device_cut_status", state.status)
            assertTrue(state.subtitle.contains("Ann"))
            assertTrue(state.history.none { it.title == Res.string.native_sync_sending_section_title })
            assertTrue(state.history.any { it.title == Res.string.native_device_removal_received })
        } finally {
            screen.scope.cancel()
        }
    }

    @Test
    fun offersAreLiveAndScopedToTheReceivingRegistration() = runBlocking {
        val host = firstDevice()
        val peer = pairDevice(host, "B")
        val presence = NativeDevicePresence(host.manager, host.sessions)
        val offers = withTimeout(10.seconds) {
            presence.capabilities(host.accountId, host.device, peer.device).take(2).onEach { offer ->
                if (offer.observedAt == null) {
                    host.locked {
                        val peers = NativePeers(it, host.accountId)
                        peers.recordHello(host.device, peer.device, listOf(1uL), listOf(2), host.now)
                    }
                }
            }.toList()
        }
        val stale = presence.capabilities(host.accountId, peer.device, peer.device).first()
        assertEquals(NativePeers.Capabilities(), stale)
        val screen = NativeFakeScreen()
        try {
            val record = assertNotNull(host.peopleQuery().deviceRecord(host.accountId, peer.device).first())
            val state = screen.create().nativeDeviceDetailsState(record, NativeSyncSnapshot(), offers.last(), dates)
            val rows = state.compatibility.associate { it.title to it.value }
            assertEquals("1", rows[Res.string.native_device_formats])
            assertEquals("2", rows[Res.string.native_device_profiles])
        } finally {
            screen.scope.cancel()
        }
    }

    @Test
    fun localDeviceDoesNotShowItsOwnConnectionOrQueue() = runBlocking {
        val host = firstDevice()
        val people = host.peopleQuery()
        assertNull(people.deviceRecord(host.accountId, host.person).first())
        val record = assertNotNull(people.deviceRecord(host.accountId, host.device).first())
        val screen = NativeFakeScreen()
        try {
            val state = screen.create().nativeDeviceDetailsState(
                record,
                NativeSyncSnapshot(),
                NativePeers.Capabilities(),
                dates,
            )
            assertEquals("app_link_this_device", state.status)
            assertEquals(listOf(Res.string.native_device_first_seen), state.history.map { it.title })
        } finally {
            screen.scope.cancel()
        }
    }
}
