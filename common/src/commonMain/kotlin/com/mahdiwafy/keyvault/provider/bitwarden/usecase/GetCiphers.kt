package com.mahdiwafy.keyvault.provider.bitwarden.usecase

import com.mahdiwafy.keyvault.common.model.DSecret
import com.mahdiwafy.keyvault.common.model.create.EditSource
import com.mahdiwafy.keyvault.common.model.create.CipherVersion
import com.mahdiwafy.keyvault.common.usecase.CipherSnapshot
import com.mahdiwafy.keyvault.common.usecase.GetCipherSnapshots
import com.mahdiwafy.keyvault.common.usecase.GetCiphers
import com.mahdiwafy.keyvault.common.usecase.WindowCoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.shareIn

/**
 * @author Wafy
 */
class GetCiphersImpl internal constructor(
    private val getCipherSnapshots: GetCipherSnapshots,
    private val windowCoroutineScope: WindowCoroutineScope,
) : GetCiphers {
    private val sharedFlow = getCipherSnapshots()
        .map { snapshots ->
            snapshots
                .map(CipherSnapshot::cipher)
        }
        .shareIn(windowCoroutineScope, SharingStarted.WhileSubscribed(5000L, replayExpirationMillis = 0), replay = 1)

    override fun invoke(): Flow<List<DSecret>> = sharedFlow

    override fun observeForEdit(accountId: String, id: String): Flow<EditSource<DSecret, CipherVersion>?> =
        getCipherSnapshots()
            .map { snapshots ->
                snapshots.firstOrNull { it.key.cipherId == id && it.cipher.accountId == accountId }
            }
            .distinctUntilChanged()
            .map { item ->
                item?.let { EditSource(it.cipher, CipherVersion(accountId, id, it.key.dataRevCounter)) }
            }

    override fun observeForMerge(originals: List<DSecret>): Flow<List<EditSource<DSecret, CipherVersion>>?> {
        val ids = originals.map { it.id }.toSet()
        return getCipherSnapshots()
            .map { snapshots ->
                val selected = snapshots.asSequence()
                    .filter { it.key.cipherId in ids }
                    .associateBy { it.key.cipherId }
                originals.map { original ->
                    selected[original.id]?.takeIf { it.cipher.accountId == original.accountId }
                }
            }
            .distinctUntilChanged()
            .map batch@{ selected ->
                selected.map { snapshot ->
                    val (cipher, key) = snapshot ?: return@batch null
                    EditSource(cipher, CipherVersion(cipher.accountId, key.cipherId, key.dataRevCounter))
                }
            }
    }
}
