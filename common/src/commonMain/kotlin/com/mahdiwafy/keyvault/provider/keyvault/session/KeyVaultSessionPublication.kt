package com.mahdiwafy.keyvault.provider.keyvault.session

/** Keeps a live session leased while an operation changes its roster and publishes it. */
interface KeyVaultSessionPublication {
    /**
     * Publishes to the sessions captured before the change, waiting at most [timeoutMs].
     * Success means the roster was written, not that a peer stored it durably.
     */
    suspend fun publish(timeoutMs: Long): Boolean

    /** Releases the lease, after publication or failure. */
    suspend fun close()
}
