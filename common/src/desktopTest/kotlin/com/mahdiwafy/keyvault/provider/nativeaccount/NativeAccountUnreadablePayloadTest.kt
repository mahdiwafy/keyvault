package com.mahdiwafy.keyvault.provider.nativeaccount

import com.mahdiwafy.keyvault.feature.nativeaccount.codec.Entries
import com.mahdiwafy.keyvault.feature.nativeaccount.codec.EntryPlace
import com.mahdiwafy.keyvault.feature.nativeaccount.codec.PayloadFields
import com.mahdiwafy.keyvault.feature.nativeaccount.codec.WhatFields
import com.mahdiwafy.keyvault.feature.nativeaccount.model.FieldPath
import com.mahdiwafy.keyvault.feature.nativeaccount.model.Id
import com.mahdiwafy.keyvault.feature.nativeaccount.model.KeyRef
import com.mahdiwafy.keyvault.feature.nativeaccount.pass.PayloadState
import com.mahdiwafy.keyvault.feature.nativeaccount.write.ChangeRequest
import com.mahdiwafy.keyvault.feature.nativeaccount.write.WritePlace
import com.mahdiwafy.keyvault.feature.nativeaccount.write.WritePlan
import com.mahdiwafy.keyvault.feature.nativeaccount.write.planChange
import com.mahdiwafy.keyvault.provider.nativeaccount.crypto.nativeSigningKey
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs

/**
 * A payload whose bytes match its header and that nobody can read: kept
 * as received, and for every rule not there, so it replaces nothing.
 */
class NativeAccountUnreadablePayloadTest {
    private val account = newTestNativeAccount()

    @Test
    fun `an unreadable payload replaces nothing, also after a rebuild`() {
        val item = newItemId()
        val place = WritePlace.Collection(account.collection)
        val old = account.write(place, item, 1_000uL, listOf(value("/login/password", text("old")))).single()

        // An entry that replaces the password, whose payload carries another path than its
        // header sets: its bytes are its header's, and it does not read.
        val sealed = account.database.transactionWithResult {
            val store = account.store()
            val request = ChangeRequest(place, item, 2_000uL, listOf(FieldPath("/login/password")), emptyList())
            val change = assertIs<WritePlan.Planned>(planChange(store, request, store::lastWritten)).change
            val gen = assertIs<KeyRef.OfCollection>(change.key).key
            val keys = checkNotNull(store.workingKeys(change.key, account.collection))
            try {
                Entries(account.primitives).seal(
                    place = EntryPlace(change.account, change.device, change.auth, change.prev, gen),
                    what = WhatFields(item, change.time, listOf("/login/password"), emptyList(), listOf(old.id)),
                    payload = PayloadFields(listOf(value("/login/username", text("me"))), emptyList()),
                    keys = keys,
                    device = nativeSigningKey(account.draft.secrets.deviceSigningSeed),
                )
            } finally {
                keys.wipe()
            }
        }
        account.arrive(listOf(sealed.header to sealed.payload))
        val unreadable = Entries(account.primitives).read(sealed.header).ok().id

        assertEquals("unreadable", payloadColumn(unreadable, "state"))
        assertEquals(sealed.payload!!.size.toString(), payloadColumn(unreadable, "length(bytes)"))
        account.database.transaction {
            val store = account.store()
            assertEquals(PayloadState.Absent, store.payload(unreadable))
            assertFalse(unreadable in store.holdings().payloads)
        }
        // The value it would replace is not due: it is the last one anyone can read.
        assertEquals("held", payloadColumn(old.id, "state"))
        assertEquals("NULL", payloadColumn(old.id, "dueSince"))
        account.rebuild(account.now)
        assertEquals("NULL", payloadColumn(old.id, "dueSince"))
        assertEquals("unreadable", payloadColumn(unreadable, "state"))
    }

    private fun payloadColumn(
        entry: Id,
        column: String,
    ): String = account.rows(
        "SELECT $column FROM nativePayload WHERE accountId = ? AND hex(entryId) = '${entry.toString().uppercase()}'",
        1,
    ).single()
}
