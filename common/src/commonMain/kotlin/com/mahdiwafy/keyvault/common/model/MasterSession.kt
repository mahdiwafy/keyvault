package com.mahdiwafy.keyvault.common.model

import arrow.optics.optics
import com.mahdiwafy.keyvault.common.service.vault.VaultSession
import kotlin.time.Instant

@optics
sealed interface MasterSession {
    companion object;

    @optics
    data class Key(
        val masterKey: MasterKey,
        val session: VaultSession,
        val origin: Origin,
        val createdAt: Instant,
    ) : MasterSession {
        companion object;

        sealed interface Origin

        /**
         * The key was loaded from the file system. You can not
         * assume that the user is authenticated.
         */
        data object Persisted : Origin

        /**
         * The key was typed by a user. You can assume that the
         * user is authenticated.
         */
        data object Authenticated : Origin
    }

    @optics
    data class Empty(
        val lockInfo: LockInfo? = null,
    ) : MasterSession {
        companion object;

        @optics
        data class LockInfo(
            val type: LockReason,
            val timestamp: Instant,
            val reason: String,
        ) {
            companion object
        }
    }
}
