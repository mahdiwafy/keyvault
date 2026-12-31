package com.mahdiwafy.keyvault.common.service.review.impl

import com.mahdiwafy.keyvault.common.service.Files
import com.mahdiwafy.keyvault.common.service.keyvalue.KeyValueStore
import com.mahdiwafy.keyvault.common.service.keyvalue.asInstant
import com.mahdiwafy.keyvault.common.service.keyvalue.setAndCommit
import com.mahdiwafy.keyvault.common.service.review.ReviewLog
import kotlin.time.Instant

/**
 * @author Wafy
 */
class ReviewLogImpl(
    private val store: KeyValueStore,
) : ReviewLog {
    companion object {
        private const val KEY_LAST_REQUESTED_AT = "last_requested_at"

        private const val NONE_INSTANT = -1L
    }

    private val lastRequestedAtPref =
        store.getLong(KEY_LAST_REQUESTED_AT, NONE_INSTANT)

    override fun setLastRequestedAt(
        requestedAt: Instant,
    ) = lastRequestedAtPref
        .setAndCommit(requestedAt)

    override fun getLastRequestedAt() = lastRequestedAtPref.asInstant()
}
