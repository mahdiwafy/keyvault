package com.mahdiwafy.keyvault.feature.nativeaccount.keep

import com.mahdiwafy.keyvault.feature.nativeaccount.account.AccountState
import com.mahdiwafy.keyvault.feature.nativeaccount.chain.HeaderVerdicts
import com.mahdiwafy.keyvault.feature.nativeaccount.chain.collectionOf
import com.mahdiwafy.keyvault.feature.nativeaccount.item.Fields
import com.mahdiwafy.keyvault.feature.nativeaccount.item.heldItems
import com.mahdiwafy.keyvault.feature.nativeaccount.model.EntryHeader
import com.mahdiwafy.keyvault.feature.nativeaccount.model.FieldKey
import com.mahdiwafy.keyvault.feature.nativeaccount.model.Holdings
import com.mahdiwafy.keyvault.feature.nativeaccount.model.Id
import com.mahdiwafy.keyvault.feature.nativeaccount.model.ItemKey
import com.mahdiwafy.keyvault.feature.nativeaccount.model.Taken

/**
 * Erases the payloads that rows 1 and 4 make due, at once, as the model
 * does: the 30 days, the two days in a row, and rows 2 and 3 are the caller's, see
 * [ErasingRules] and [decideByClock]. Answers the entries whose payload went.
 *
 * Every payload is judged by what the device holds before this call, so the answer does not
 * depend on the order they are judged in.
 */
fun erase(
    holdings: Holdings,
    state: AccountState,
    verdicts: HeaderVerdicts,
    fields: Fields,
): Taken<Set<Id>> {
    val rules = ErasingRules(holdings, state, verdicts.cutOffs)
    val gone = heldItems(holdings, verdicts, fields).values
        .flatMap { item ->
            rules.rows(item).filterValues { it.any(ROWS_AT_ONCE::contains) }.keys
        }
        .toSet()
    return Taken(gone, holdings.copy(payloads = holdings.payloads - gone, erased = holdings.erased + gone))
}

/** The rows the model erases by, at once. */
private val ROWS_AT_ONCE = setOf(ErasingRow.Replaced, ErasingRow.CollectionDeleted)

/**
 * `true` if a device takes again the payload of [header] that it erased: the entry wins a
 * field it sets, or is also there.
 */
fun takesErasedPayloadAgain(
    header: EntryHeader,
    holdings: Holdings,
    fields: Fields,
): Boolean {
    val item = ItemKey(holdings.collectionOf(header), header.change.item)
    return header.change.set.any { path ->
        val field = fields.fields[FieldKey(item, path)]
        field != null && (field.winner == header.id || header.id in field.alsoThere)
    }
}
