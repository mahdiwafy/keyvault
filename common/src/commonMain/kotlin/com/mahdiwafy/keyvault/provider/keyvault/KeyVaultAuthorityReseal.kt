package com.mahdiwafy.keyvault.provider.keyvault

import com.mahdiwafy.keyvault.common.io.bind
import com.mahdiwafy.keyvault.common.io.effectMap
import com.mahdiwafy.keyvault.common.io.runCatchingUnlessCancelled
import com.mahdiwafy.keyvault.common.model.P2pGroupId
import com.mahdiwafy.keyvault.common.service.database.vault.VaultDatabaseManager
import com.mahdiwafy.keyvault.core.store.bitwarden.P2pAuthority
import com.mahdiwafy.keyvault.core.store.bitwarden.P2pMembership
import com.mahdiwafy.keyvault.feature.p2psync.P2pJson
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO

private const val TAG = "KeyVaultAuthorityReseal"

/**
 * The authority key of this device in the group [groupId]: the [sealed] one the database
 * holds, and the same key [resealed] under the new master password.
 */
class KeyVaultAuthorityReseal(
    val groupId: String,
    val sealed: P2pAuthority,
    val resealed: P2pAuthority,
)

/**
 * The authority keys of this device, re-sealed under a new master password, see
 * [prepareReseals].
 *
 * @property reseals the keys to write with [commitReseals].
 * @property stale the groups whose key the old master password does not open: this device
 *   can not add or remove devices there.
 */
class KeyVaultAuthorityReseals(
    val reseals: List<KeyVaultAuthorityReseal>,
    val stale: List<String>,
)

/**
 * Re-seals the authority key of this device in every sync group of the vault [db] under the
 * [newPassword] instead of the [oldPassword], in memory only. The key derivation is slow, so
 * call it before the database is re-keyed, then write the keys with [commitReseals].
 *
 * @throws Exception if the groups can not be read, or a key fails to re-seal for another
 *   reason than the old password not opening it.
 */
suspend fun KeyVaultAuthorityKeys.prepareReseals(
    db: VaultDatabaseManager,
    oldPassword: String,
    newPassword: String,
): KeyVaultAuthorityReseals {
    val sealed = db
        .get()
        .effectMap(Dispatchers.IO) { database ->
            database.p2pGroupQueries
                .getAll()
                .executeAsList()
                .mapNotNull { row ->
                    val membership = runCatching {
                        P2pJson.decodeFromString(P2pMembership.serializer(), row.membership)
                    }.getOrNull()
                    membership?.device?.authority?.let { row.groupId to it }
                }
        }
        .bind()
    val reseals = mutableListOf<KeyVaultAuthorityReseal>()
    val stale = mutableListOf<String>()
    sealed.forEach { (groupId, authority) ->
        val resealed = reseal(authority, oldPassword, newPassword).bind()
        if (resealed != null) {
            reseals += KeyVaultAuthorityReseal(groupId, authority, resealed)
        } else {
            stale += groupId
        }
    }
    return KeyVaultAuthorityReseals(reseals, stale)
}

/**
 * Writes the [reseals] of [prepareReseals], each one only if its group still holds the key
 * it replaces. Fast: call it once the database was re-keyed.
 *
 * Throws only a fatal error. Returns the groups whose key it did not write although the
 * group still has one: the key changed meanwhile, or the write failed. [onError] hears why
 * a write failed.
 */
suspend fun commitReseals(
    db: VaultDatabaseManager,
    reseals: List<KeyVaultAuthorityReseal>,
    onError: suspend (Throwable) -> Unit = {},
): List<String> = reseals
    .filterNot { reseal ->
        runCatchingUnlessCancelled { commitReseal(db, reseal) }
            .getOrElse { e ->
                onError(e)
                false
            }
    }
    .map { it.groupId }

/** Returns `false` if the group has another authority key than the one [reseal] replaces. */
private suspend fun commitReseal(
    db: VaultDatabaseManager,
    reseal: KeyVaultAuthorityReseal,
): Boolean = db
    .mutate(TAG) { database ->
        // The group, or its key, is gone: nothing is left to re-seal.
        val current = database.p2pMembershipOrNull(P2pGroupId(reseal.groupId))
            ?: return@mutate true
        val authority = current.device.authority
            ?: return@mutate true
        // The key changed meanwhile; the old password may still seal it.
        if (authority != reseal.sealed) {
            return@mutate false
        }
        val updated = current.copy(device = current.device.copy(authority = reseal.resealed))
        database.p2pGroupQueries.updateMembership(
            membership = P2pJson.encodeToString(P2pMembership.serializer(), updated),
            groupId = reseal.groupId,
        )
        true
    }
    .bind()

/**
 * Re-seals the authority keys of this device as the master password changes, see
 * [prepareReseals] and [commitReseals].
 */
interface KeyVaultAuthorityResealer {
    suspend fun prepare(
        db: VaultDatabaseManager,
        oldPassword: String,
        newPassword: String,
    ): KeyVaultAuthorityReseals

    suspend fun commit(
        db: VaultDatabaseManager,
        reseals: List<KeyVaultAuthorityReseal>,
        onError: suspend (Throwable) -> Unit,
    ): List<String>
}

/** Returns the [KeyVaultAuthorityResealer] that re-seals with the [keys]. */
fun KeyVaultAuthorityResealer(
    keys: KeyVaultAuthorityKeys,
): KeyVaultAuthorityResealer = object : KeyVaultAuthorityResealer {
    override suspend fun prepare(
        db: VaultDatabaseManager,
        oldPassword: String,
        newPassword: String,
    ) = keys.prepareReseals(db, oldPassword, newPassword)

    override suspend fun commit(
        db: VaultDatabaseManager,
        reseals: List<KeyVaultAuthorityReseal>,
        onError: suspend (Throwable) -> Unit,
    ) = commitReseals(db, reseals, onError)
}
