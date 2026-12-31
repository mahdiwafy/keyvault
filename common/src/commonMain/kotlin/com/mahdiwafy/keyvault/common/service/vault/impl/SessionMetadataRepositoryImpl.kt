package com.mahdiwafy.keyvault.common.service.vault.impl

import com.mahdiwafy.keyvault.common.io.flatMap
import com.mahdiwafy.keyvault.common.io.io
import com.mahdiwafy.keyvault.common.io.map
import com.mahdiwafy.keyvault.common.service.Files
import com.mahdiwafy.keyvault.common.service.keyvalue.KeyValuePreference
import com.mahdiwafy.keyvault.common.service.keyvalue.KeyValueStore
import com.mahdiwafy.keyvault.common.service.vault.SessionMetadataReadWriteRepository
import kotlin.time.Instant
import kotlinx.coroutines.flow.map

/**
 * @author Wafy
 */
class SessionMetadataRepositoryImpl(
    private val store: KeyValueStore,
) : SessionMetadataReadWriteRepository {
    companion object {
        private const val KEY_LAST_PASSWORD_USE_TIMESTAMP = "last_password_use_timestamp"

        private const val NONE_INSTANT = -1L
    }

    private val lastPasswordUseTimestamp =
        store.getLong(KEY_LAST_PASSWORD_USE_TIMESTAMP, NONE_INSTANT)

    override fun setLastPasswordUseTimestamp(instant: Instant?) = lastPasswordUseTimestamp
        .setAndCommit(instant)

    override fun getLastPasswordUseTimestamp() = lastPasswordUseTimestamp
        .asInstant()

    private fun KeyValuePreference<Long>.setAndCommit(instant: Instant?) = io(instant)
        .map { instant ->
            instant?.toEpochMilliseconds()
                ?: NONE_INSTANT
        }
        .flatMap(this::setAndCommit)

    private fun KeyValuePreference<Long>.asInstant() = this
        .map { millis ->
            millis.takeUnless { it == NONE_INSTANT }
                ?.let(Instant::fromEpochMilliseconds)
        }
}
