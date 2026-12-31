package com.mahdiwafy.keyvault.provider.bitwarden.upload.impl

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.io.bind
import com.mahdiwafy.keyvault.common.io.effectMap
import com.mahdiwafy.keyvault.common.io.throwIfFatalOrCancellation
import com.mahdiwafy.keyvault.common.service.database.vault.VaultDatabaseManager
import com.mahdiwafy.keyvault.common.service.logging.LogLevel
import com.mahdiwafy.keyvault.common.service.logging.LogRepository
import com.mahdiwafy.keyvault.core.store.bitwarden.pendingAttachmentUploads
import com.mahdiwafy.keyvault.core.store.bitwarden.pendingFileUploads
import com.mahdiwafy.keyvault.provider.bitwarden.upload.PendingUploadCoordinator
import com.mahdiwafy.keyvault.provider.bitwarden.upload.PendingUploadFile
import com.mahdiwafy.keyvault.provider.bitwarden.upload.PendingUploadGarbageCollector
import com.mahdiwafy.keyvault.provider.bitwarden.upload.PendingUploadRef
import com.mahdiwafy.keyvault.provider.bitwarden.upload.PendingUploadScope
import com.mahdiwafy.keyvault.provider.bitwarden.upload.PendingUploadTarget
import kotlin.time.Clock
import kotlin.time.Duration
import kotlin.time.Duration.Companion.hours
import kotlin.time.Instant
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO

@Suppress("TooGenericExceptionCaught")
class PendingUploadGarbageCollectorImpl(
    private val db: VaultDatabaseManager,
    private val pendingUploadCoordinator: PendingUploadCoordinator,
    private val logRepository: LogRepository,
    private val now: () -> Instant = Clock.System::now,
    private val gracePeriod: Duration = DEFAULT_GRACE_PERIOD,
) : PendingUploadGarbageCollector {
    init {
        require(!gracePeriod.isNegative()) {
            "Pending-upload cleanup grace period must not be negative."
        }
    }

    override fun invoke(
        accountId: String,
    ): IO<Unit> = {
        try {
            // Only the reference snapshot needs the database. The sweep runs
            // outside of it: the grace period, not a database lock, is what
            // protects a file between staging it and committing its metadata.
            val referencesByNamespace = db
                .get()
                .effectMap(Dispatchers.IO) { database ->
                    mapOf(
                        PendingUploadTarget.CipherAttachment.NAMESPACE to database
                            .cipherQueries
                            .getByAccountId(accountId = accountId)
                            .executeAsList()
                            .references { row -> row.data_.pendingAttachmentUploads() },
                        PendingUploadTarget.SendFile.NAMESPACE to database
                            .sendQueries
                            .getByAccountId(accountId = accountId)
                            .executeAsList()
                            .references { row -> row.data_.pendingFileUploads() },
                    )
                }
                .bind()

            sweepEveryNamespace(
                accountId = accountId,
                olderThan = now() - gracePeriod,
                referencesByNamespace = referencesByNamespace,
            )
        } catch (e: Throwable) {
            e.throwIfFatalOrCancellation()
            logRepository.add(
                tag = TAG,
                message = "Failed to sweep stale pending uploads for account '$accountId': $e",
                level = LogLevel.WARNING,
            )
        }
    }

    override fun purge(
        accountId: String,
    ): IO<Unit> = {
        // No references and no grace period: everything staged for this
        // account is garbage once the account itself is gone.
        sweepEveryNamespace(
            accountId = accountId,
            olderThan = Instant.DISTANT_FUTURE,
        )
    }

    private suspend fun sweepEveryNamespace(
        accountId: String,
        olderThan: Instant,
        referencesByNamespace: Map<String, Set<PendingUploadRef>> = emptyMap(),
    ) = PendingUploadTarget.NAMESPACES.forEach { namespace ->
        sweepOrphansBestEffort(
            scope = PendingUploadScope(accountId, namespace),
            references = referencesByNamespace[namespace].orEmpty(),
            olderThan = olderThan,
        )
    }

    private suspend fun sweepOrphansBestEffort(
        scope: PendingUploadScope,
        references: Set<PendingUploadRef>,
        olderThan: Instant,
    ) {
        try {
            pendingUploadCoordinator.sweepOrphans(
                scope = scope,
                references = references,
                olderThan = olderThan,
            )
        } catch (e: Throwable) {
            e.throwIfFatalOrCancellation()
            logRepository.add(
                tag = TAG,
                message = "Failed to sweep stale pending uploads in namespace '${scope.namespace}': $e",
                level = LogLevel.WARNING,
            )
        }
    }

    companion object {
        private const val TAG = "PendingUploadCleanup"
        private val DEFAULT_GRACE_PERIOD = 24.hours
    }
}

private fun <T> List<T>.references(
    uploads: (T) -> Set<PendingUploadFile>,
): Set<PendingUploadRef> = asSequence()
    .flatMap(uploads)
    .mapTo(mutableSetOf()) { it.ref }
