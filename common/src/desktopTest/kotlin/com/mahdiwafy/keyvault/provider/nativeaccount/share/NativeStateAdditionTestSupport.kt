package com.mahdiwafy.keyvault.provider.nativeaccount.share

import com.mahdiwafy.keyvault.core.store.bitwarden.BitwardenCipher
import com.mahdiwafy.keyvault.feature.nativeaccount.codec.Bundle
import com.mahdiwafy.keyvault.feature.nativeaccount.codec.PublicBytes
import com.mahdiwafy.keyvault.feature.nativeaccount.give.GiveQuestions
import com.mahdiwafy.keyvault.feature.nativeaccount.model.GrantLevel
import com.mahdiwafy.keyvault.feature.nativeaccount.model.Id
import com.mahdiwafy.keyvault.feature.nativeaccount.write.HostStatementWriter
import com.mahdiwafy.keyvault.feature.nativeaccount.write.RemovalTarget
import com.mahdiwafy.keyvault.feature.nativeaccount.write.Signed
import com.mahdiwafy.keyvault.feature.nativeaccount.write.SignedRemoval
import com.mahdiwafy.keyvault.provider.nativeaccount.host.NativeHostAnswer
import com.mahdiwafy.keyvault.provider.nativeaccount.host.NativeSigned
import com.mahdiwafy.keyvault.provider.nativeaccount.noteRow
import com.mahdiwafy.keyvault.provider.nativeaccount.rows.NativeAccountRows
import com.mahdiwafy.keyvault.provider.nativeaccount.save.NativeChange
import com.mahdiwafy.keyvault.provider.nativeaccount.sync.NativeArrivals
import com.mahdiwafy.keyvault.provider.nativeaccount.sync.SyncDevice
import com.mahdiwafy.keyvault.provider.nativeaccount.sync.lockedTakingRemovals
import kotlin.test.assertIs

/** The shareable roles: a private account has no other person, no `create` after its first and no `rename`. */
internal fun sharedRoles(check: NativeVaultFixture.() -> Unit) {
    VaultRole.HOST.withVault(check)
    VaultRole.GUEST.withVault(check)
}

/** [NativeVaultFixture.receive] of statement bytes [from] does not hold. */
internal fun NativeVaultFixture.receiveBytes(
    from: SyncDevice,
    vararg statements: PublicBytes,
) {
    val arrivals = NativeArrivals(peer.primitives)
    val read = arrivals.read(Bundle(statements = statements.toList()))
    peer.lockedTakingRemovals { db, removals ->
        arrivals.takeIn(db, peer.accountId, from.device, read, emptySet(), peer.now, removals)
    }
}

/**
 * A `personRemove` of [removed], signed as if [unknown] were not held: it declares no new key
 * for it, so its key closes and the module asks for a `rekey`. The removal's id.
 */
internal fun SyncDevice.removeWithoutKnowing(
    removed: Id,
    unknown: Id,
): Id = signByModule { store, sources ->
    val questions = object : GiveQuestions by store {
        override fun statements() = store.statements().let { held ->
            held.copy(statements = held.statements - unknown)
        }
    }
    val target = RemovalTarget.PersonRemove(removed)
    val signed = HostStatementWriter(primitives).remove(questions, target, signer(), sources)
    val removal = assertIs<Signed.Done<SignedRemoval>>(signed, "$signed").value
    NativeSigned(removal.statement, removal.newKeys)
}

/** Work, a note in it, the `rekey`s that reopen it, and the new key of Work they declare. */
internal class Reopening(
    val work: Id,
    val note: BitwardenCipher,
    val rekeys: List<Id>,
    val key: Id,
)

/**
 * Work, which the primary's person reads, with a note the peer holds. Ben's removal, signed as if
 * Work were not held, closes its key; the host signs the `rekey`s that reopen it. The peer holds
 * the removal and not the `rekey`s. [block] runs while Ben's database is open.
 */
internal fun NativeVaultFixture.reopenWork(block: (Reopening) -> Unit) {
    val work = host.hostCreate("Work")
    if (role == VaultRole.GUEST) host.hostGrant(work, primary.person, GrantLevel.Edit)
    val note = noteRow("At work")
    host.saved(NativeChange.NewItem(note, work.toString()))
    val ben = inviteGuest(host, "Ben")
    ben.driver.use {
        handOver(host, peer)
        receive(host, host.removeWithoutKnowing(removed = ben.person, unknown = work))
        peer.checkAgainstRebuild()
        val before = host.keyStateHeld()
        val rekeys = assertIs<NativeHostAnswer.Signed>(host.hostRekey()).statements
        val key = (host.keyStateHeld() - before).single { it.collection == work }.key
        block(Reopening(work, note, rekeys, key))
    }
}

/**
 * Sets the `gen` of the held header [entry] on [this] device to [key] by SQL, then rebuilds its
 * facts and rows from that, so that they are what a rebuild gives before anything arrives.
 */
internal fun SyncDevice.regenerate(
    entry: Id,
    key: Id,
) = locked { database ->
    database.transaction {
        driver.execute(null, "UPDATE nativeEntry SET gen = ? WHERE accountId = ? AND entryId = ?", 3) {
            bindBytes(0, key.toByteArray())
            bindString(1, accountId)
            bindBytes(2, entry.toByteArray())
        }
        NativeAccountRows(database, store(), primitives).rebuild(now)
    }
}
