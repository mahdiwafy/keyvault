package com.mahdiwafy.keyvault.provider.bitwarden.usecase

import com.mahdiwafy.keyvault.common.exception.NativeItemChangedException
import com.mahdiwafy.keyvault.common.exception.NativePurgeRefusedException
import com.mahdiwafy.keyvault.common.exception.NativeSaveRefusedException
import com.mahdiwafy.keyvault.common.exception.PasswordMismatchException
import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.io.bind
import com.mahdiwafy.keyvault.common.io.effectMap
import com.mahdiwafy.keyvault.common.io.ioEffect
import com.mahdiwafy.keyvault.common.io.map
import com.mahdiwafy.keyvault.common.service.database.vault.VaultDatabaseManager
import com.mahdiwafy.keyvault.common.usecase.RemoveCipherById
import com.mahdiwafy.keyvault.core.store.bitwarden.BitwardenCipher
import com.mahdiwafy.keyvault.core.store.bitwarden.NativeAccountToken.Secret
import com.mahdiwafy.keyvault.core.store.bitwarden.deleted
import com.mahdiwafy.keyvault.core.store.bitwarden.service
import com.mahdiwafy.keyvault.feature.localization.wrap
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.util.CipherParts
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.util.ModifyCipherById
import com.mahdiwafy.keyvault.provider.nativeaccount.host.NativeHostAnswer
import com.mahdiwafy.keyvault.provider.nativeaccount.host.NativeHostStatements
import com.mahdiwafy.keyvault.provider.nativeaccount.keys.NativeApproval
import com.mahdiwafy.keyvault.provider.nativeaccount.save.NativeRead
import com.mahdiwafy.keyvault.provider.nativeaccount.save.NativeRefusal
import com.mahdiwafy.keyvault.provider.nativeaccount.save.NativeRowKind
import com.mahdiwafy.keyvault.provider.nativeaccount.save.nativeItemsByAccount
import com.mahdiwafy.keyvault.res.Res
import com.mahdiwafy.keyvault.res.native_password_finishing
import com.mahdiwafy.keyvault.res.native_password_repair
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO

/**
 * @author Wafy
 */
class RemoveCipherByIdImpl(
    private val modifyCipherById: ModifyCipherById,
    private val nativeHost: NativeHostStatements,
    private val db: VaultDatabaseManager,
) : RemoveCipherById {
    override val signedPurge: RemoveCipherById.Approvals = object : RemoveCipherById.Approvals {
        override val manager get() = nativeHost.approvals

        override fun singleAccount(ids: Set<String>): IO<String?> =
            nativeItemsByAccount(ids).map { it.keys.singleOrNull() }

        override fun purgeApproved(reads: Map<String, Long>, approval: NativeApproval): IO<Unit> =
            performPurge(reads, approval)
    }

    companion object {
        private const val TAG = "RemoveCipherById.bitwarden"
    }

    override fun invoke(
        cipherIds: Set<String>,
    ): IO<Unit> = performRemoveCipher(
        cipherIds = cipherIds,
    ).map { Unit }

    override fun nativeOf(
        cipherIds: Set<String>,
    ): IO<Set<String>> = modifyCipherById.nativeCipherIds(cipherIds)

    override fun purge(
        reads: Map<String, Long>,
        password: String,
    ): IO<Unit> = performPurge(reads, NativeApproval.Password(password))

    private fun performPurge(
        reads: Map<String, Long>,
        approval: NativeApproval,
    ): IO<Unit> = ioEffect {
        val byAccount = nativeItemsByAccount(reads.keys).bind()
        if (approval is NativeApproval.Device && byAccount.size != 1) throw NativeItemChangedException()
        // A row that went since the screen read it: nothing is deleted.
        if (byAccount.values.sumOf { it.size } != reads.size) throw NativeItemChangedException()
        // Every account's rows are checked before any account signs: a row of one written
        // since deletes nothing of another. Each purge below still checks its own.
        if (!areCurrent(reads).bind()) throw NativeItemChangedException()
        byAccount.forEach { (accountId, ids) ->
            // Each signs a purge of its own: an account the password does
            // not open stops the rest, and deletes nothing of its own.
            val rows = ids.map { NativeRead(NativeRowKind.Cipher, it, reads.getValue(it)) }
            when (val answer = nativeHost.purgeApproved(accountId, rows, approval).bind()) {
                is NativeHostAnswer.Signed -> Unit
                NativeHostAnswer.WrongPassword -> throw PasswordMismatchException()
                NativeHostAnswer.NoAccount -> throw NativeSaveRefusedException(NativeRefusal.NoAccount)
                is NativeHostAnswer.Changed -> throw NativeItemChangedException()
                // Even a refusal without a reason must stop the rest of the selection.
                is NativeHostAnswer.Refused,
                NativeHostAnswer.PlanChanged,
                NativeHostAnswer.CutsItself,
                -> throw NativePurgeRefusedException()
            }
        }
    }

    /** Whether each row of [reads] is there, under the lock, with the revision it was read at. */
    private fun areCurrent(
        reads: Map<String, Long>,
    ): IO<Boolean> = db.mutate(TAG) { database ->
        reads.all { (cipherId, revision) ->
            database.cipherQueries.getRevisionByCipherId(cipherId).executeAsOneOrNull() == revision
        }
    }

    /** The items of [cipherIds] that are of a native account, by their account. */
    private fun nativeItemsByAccount(
        cipherIds: Set<String>,
    ): IO<Map<String, List<String>>> = db
        .get()
        .effectMap(Dispatchers.IO) { database ->
            // Check all accounts before prompting, then again before the first one signs.
            database.nativeItemsByAccount(cipherIds) { token ->
                when {
                    token.pendingRewrap != null ->
                        throw NativePurgeRefusedException(Res.string.native_password_finishing.wrap())
                    Secret.SigningSeed in token.repair ->
                        throw NativePurgeRefusedException(Res.string.native_password_repair.wrap())
                }
            }
        }

    private fun performRemoveCipher(
        cipherIds: Set<String>,
    ) = modifyCipherById(
        cipherIds = cipherIds,
        // A native row is never marked: deleting it for good is the host's purge.
        parts = CipherParts.None,
        checkIfStub = false, // we want to be able to delete failed items
    ) { model ->
        var new = model
        new = new.copy(
            data_ = BitwardenCipher.service.deleted.set(new.data_, true),
        )
        new
    }
}
