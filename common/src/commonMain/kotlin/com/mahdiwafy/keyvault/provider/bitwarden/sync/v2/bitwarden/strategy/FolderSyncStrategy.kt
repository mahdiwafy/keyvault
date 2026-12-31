package com.mahdiwafy.keyvault.provider.bitwarden.sync.v2.bitwarden.strategy

import com.mahdiwafy.keyvault.core.store.bitwarden.BitwardenFolder
import com.mahdiwafy.keyvault.provider.bitwarden.entity.FolderEntity
import com.mahdiwafy.keyvault.provider.bitwarden.sync.v2.core.LocalItemMeta
import com.mahdiwafy.keyvault.provider.bitwarden.sync.v2.core.ServerItemMeta
import com.mahdiwafy.keyvault.provider.bitwarden.sync.v2.strategy.EntitySyncStrategy
import com.mahdiwafy.keyvault.provider.bitwarden.sync.v2.strategy.buildLocalItemMeta

/**
 * Sync strategy for Bitwarden folders.
 *
 * Folders are not mergeable (`isMergeable = false`) and have no
 * soft-delete support (`deletedDate = null`).
 */
class FolderSyncStrategy : EntitySyncStrategy<BitwardenFolder, FolderEntity> {
    override fun toLocalItemMeta(entity: BitwardenFolder): LocalItemMeta =
        buildLocalItemMeta(
            localId = entity.folderId,
            service = entity.service,
            revisionDate = entity.revisionDate,
            deletedDate = null,
            isMergeable = false,
        )

    override fun toServerItemMeta(entity: FolderEntity): ServerItemMeta =
        ServerItemMeta(
            id = entity.id,
            revisionDate = entity.revisionDate,
            deletedDate = null,
        )
}
