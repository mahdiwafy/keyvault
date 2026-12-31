package com.mahdiwafy.keyvault.provider.nativeaccount.rows

import com.mahdiwafy.keyvault.data.Database
import com.mahdiwafy.keyvault.data.nativeaccount.GetRebuildItem
import com.mahdiwafy.keyvault.feature.nativeaccount.codec.Primitives
import com.mahdiwafy.keyvault.feature.nativeaccount.model.Id
import com.mahdiwafy.keyvault.feature.nativeaccount.model.ItemKey
import com.mahdiwafy.keyvault.feature.nativeaccount.pass.HeldHeader
import com.mahdiwafy.keyvault.feature.nativeaccount.pass.Outcome
import com.mahdiwafy.keyvault.feature.nativeaccount.pass.PassChange
import com.mahdiwafy.keyvault.feature.nativeaccount.pass.PayloadState
import com.mahdiwafy.keyvault.feature.nativeaccount.pass.Questions
import com.mahdiwafy.keyvault.feature.nativeaccount.pass.pass
import com.mahdiwafy.keyvault.provider.nativeaccount.store.NativeAccountStore
import com.mahdiwafy.keyvault.provider.nativeaccount.store.NativePayloadState
import com.mahdiwafy.keyvault.provider.nativeaccount.store.RebuildTimerResets
import com.mahdiwafy.keyvault.provider.nativeaccount.store.decode
import kotlin.time.Instant

/**
 * Changes to headers and payloads in a transaction with unchanged statements.
 */
data class NativeStored(
    val headers: Set<Id> = emptySet(),
    val payloads: Set<Id> = emptySet(),
    val erased: Set<Id> = emptySet(),
)

/**
 * The pass: what the save, the pass by the clock
 * and an arrival run after they store something, inside the same transaction and under the
 * same lock. It asks the protocol module's `pass` about what was stored, writes the header
 * facts and what erasing counts from, and writes again every row that something changed for.
 * Statement changes go through [NativeAccountRows] separately.
 *
 * Every header the store holds must have its facts by the end of the transaction: the module's
 * `pass` fails on a held header that has none.
 */
class NativeAccountPass(
    private val database: Database,
    private val store: NativeAccountStore,
    primitives: Primitives,
    written: NativeRowsWritten? = null,
) {
    private val rows = NativeAccountRows(database, store, primitives, written)

    fun run(
        stored: NativeStored,
        now: Instant,
    ): Outcome {
        val change = PassChange(headers = stored.headers, payloads = stored.payloads, erased = stored.erased)
        val questions = PassQuestions(store)
        val outcome = pass(questions, change)
        store.writeFacts(outcome.headers)
        val resets = RebuildTimerResets(database, store.accountId, store.checkActive)
        outcome.items.values.forEach { store.writeRebuiltErasing(it, questions.loaded, now, resets) }
        resets.flush()
        store.writeAsks(outcome.items, all = false)
        rows.writeOutcome(outcome, questions.loaded)
        rows.writeMeta(now)
        return outcome
    }
}

/** Read the payload state and previous timers with each item's headers, without sealed bytes. */
internal class PassQuestions(private val store: NativeAccountStore) : Questions by store {
    val loaded = mutableMapOf<Id, GetRebuildItem>()

    override fun item(item: ItemKey): List<HeldHeader> = store.itemRows(item).map { row ->
        store.decode(item, row).also { loaded[it.header.id] = row }
    }

    override fun payload(entry: Id): PayloadState = when (loaded.getValue(entry).state) {
        NativePayloadState.HELD -> PayloadState.Held
        NativePayloadState.ERASED -> PayloadState.Erased
        else -> PayloadState.Absent
    }
}
