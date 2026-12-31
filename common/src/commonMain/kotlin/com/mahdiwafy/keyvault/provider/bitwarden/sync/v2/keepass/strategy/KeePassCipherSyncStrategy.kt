package com.mahdiwafy.keyvault.provider.bitwarden.sync.v2.keepass.strategy

import com.mahdiwafy.keyvault.core.store.bitwarden.BitwardenCipher
import com.mahdiwafy.keyvault.provider.bitwarden.sync.v2.core.LocalItemMeta
import com.mahdiwafy.keyvault.provider.bitwarden.sync.v2.core.ServerItemMeta
import com.mahdiwafy.keyvault.provider.bitwarden.sync.v2.keepass.codec.KeePassFieldKey
import com.mahdiwafy.keyvault.provider.bitwarden.sync.v2.keepass.entity.KeePassCipher
import com.mahdiwafy.keyvault.provider.bitwarden.sync.v2.strategy.EntitySyncStrategy
import com.mahdiwafy.keyvault.provider.bitwarden.sync.v2.strategy.buildCipherLocalItemMeta

class KeePassCipherSyncStrategy(
    private val remoteFolderIdToLocalId: (String) -> String?,
    private val remoteItemsById: Map<String, KeePassCipher> = emptyMap(),
) : EntitySyncStrategy<BitwardenCipher, KeePassCipher> {
    override fun toLocalItemMeta(entity: BitwardenCipher): LocalItemMeta {
        val localId = entity.cipherId
        return recoverPublishedKeePassItem(
            local = buildCipherLocalItemMeta(entity),
            remote = remoteItemsById[localId]
                ?.let(::toServerItemMeta),
        )
    }

    override fun toServerItemMeta(entity: KeePassCipher): ServerItemMeta =
        ServerItemMeta(
            id = entity.id,
            revisionDate = entity.revisionDate,
            deletedDate = entity.deletedDate,
            localFolderId = remoteFolderIdToLocalId(entity.group.uuid.toString()),
            favorite = KeePassFieldKey.TAG_FAVORITE in entity.cipher.tags,
        )
}
