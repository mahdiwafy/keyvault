package com.mahdiwafy.keyvault.provider.nativeaccount.durability

import com.mahdiwafy.keyvault.feature.nativeaccount.account.AccessLevel
import com.mahdiwafy.keyvault.feature.nativeaccount.model.GrantLevel
import com.mahdiwafy.keyvault.feature.nativeaccount.model.Id
import com.mahdiwafy.keyvault.feature.nativeaccount.write.RemovalTarget
import com.mahdiwafy.keyvault.provider.nativeaccount.host.NativeHostAnswer
import com.mahdiwafy.keyvault.provider.nativeaccount.noteRow
import com.mahdiwafy.keyvault.provider.nativeaccount.save.NativeChange
import com.mahdiwafy.keyvault.provider.nativeaccount.save.NativeSaveAnswer
import com.mahdiwafy.keyvault.provider.nativeaccount.share.assertHoldsWhatKeyStateSays
import com.mahdiwafy.keyvault.provider.nativeaccount.share.collectionRow
import com.mahdiwafy.keyvault.provider.nativeaccount.share.handOver
import com.mahdiwafy.keyvault.provider.nativeaccount.share.hostCreate
import com.mahdiwafy.keyvault.provider.nativeaccount.share.hostGrant
import com.mahdiwafy.keyvault.provider.nativeaccount.share.hostRekey
import com.mahdiwafy.keyvault.provider.nativeaccount.share.hostRemove
import com.mahdiwafy.keyvault.provider.nativeaccount.share.inviteGuest
import com.mahdiwafy.keyvault.provider.nativeaccount.share.person
import com.mahdiwafy.keyvault.provider.nativeaccount.share.readRows
import com.mahdiwafy.keyvault.provider.nativeaccount.share.state
import com.mahdiwafy.keyvault.provider.nativeaccount.share.storedKeys
import com.mahdiwafy.keyvault.provider.nativeaccount.sync.SyncDevice
import com.mahdiwafy.keyvault.provider.nativeaccount.sync.pairDevice
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class NativeRekeyOrderTest {
    @Test
    fun `a rekey and grant cannot activate an unknown collection after restart`() = reordered(grantFirst = true)

    @Test
    fun `a rekey and collection cannot replace a missing grant after restart`() = reordered(grantFirst = false)

    private fun reordered(grantFirst: Boolean) = withSharedVault { host, guest ->
        val other = inviteGuest(host, "Other")
        val offline = pairDevice(host, "Offline owner")
        try {
            handOver(host, offline)
            withGuest(guest) { handOver(host, it) }
            val family = host.hostCreate("Family")
            val grant = host.hostGrant(family, guest.person, GrantLevel.Edit)
            // The other owner device removes a person without having seen Family. Its
            // removal closes the first key but cannot include a replacement for it.
            val removal = offline.hostRemove(RemovalTarget.PersonRemove(other.person))
            handOver(offline, host)
            val rekey = assertIs<NativeHostAnswer.Signed>(host.hostRekey()).statements.single()
            val note = noteRow("After rekey")
            host.saved(NativeChange.NewItem(note, family.toString()))
            val first = if (grantFirst) grant else family
            val last = if (grantFirst) family else grant
            for (id in listOf(removal, rekey, first)) {
                withGuest(guest) { device ->
                    val mail = queueMail(host, device, host.statementMail(device, id))
                    device.fetchMail(mail)
                    assertTrue(mail.slot(host, device).isEmpty())
                    assertNotNull(device.locked { device.store().statementBytes(id) })
                    device.assertNoAccess(family)
                }
            }
            withGuest(guest) { device ->
                device.assertNoAccess(family)
                // A rekey can deliver a key before a grant. Its collection must already exist.
                assertEquals(!grantFirst, device.storedKeys().any { it.collection == family })
                val mail = queueMail(host, device, host.statementMail(device, last))
                device.fetchMail(mail)
                assertEquals(AccessLevel.Edit, device.state().accessOf(device.person, family))
                handOver(host, device)
                assertEquals(note.name, device.cipher(note.cipherId)?.data_?.name)
                device.saved(NativeChange.NewItem(noteRow("Guest edit"), family.toString()))
            }
            withGuest(guest) { device ->
                handOver(device, host)
                assertEquals(setOf("After rekey", "Guest edit"), host.readRows(family).values.map { it.name }.toSet())
                assertEquals(host.readRows(family).keys, device.readRows(family).keys)
                assertEquals(host.storedKeys(), device.storedKeys())
                device.checkAgainstRebuild()
            }
        } finally {
            for (device in listOf(other, offline)) {
                device.driver.close()
                device.blobRoot.toFile().deleteRecursively()
            }
        }
    }

    private fun SyncDevice.assertNoAccess(collection: Id) {
        assertNull(state().accessOf(person, collection))
        if (collection !in state().created) assertTrue(storedKeys().none { it.collection == collection })
        assertNull(collectionRow(collection.toString()))
        assertTrue(readRows(collection).isEmpty())
        assertIs<NativeSaveAnswer.Refused>(save(NativeChange.NewItem(noteRow("Premature"), collection.toString())))
        assertHoldsWhatKeyStateSays()
        checkAgainstRebuild()
    }
}
