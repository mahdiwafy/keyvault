package com.mahdiwafy.keyvault.provider.bitwarden.sync.v2.bitwarden.strategy

import com.mahdiwafy.keyvault.core.store.bitwarden.BitwardenOrganization
import com.mahdiwafy.keyvault.provider.bitwarden.entity.OrganizationEntity
import com.mahdiwafy.keyvault.provider.bitwarden.sync.v2.core.LocalItemMeta
import com.mahdiwafy.keyvault.provider.bitwarden.sync.v2.core.ServerItemMeta
import com.mahdiwafy.keyvault.provider.bitwarden.sync.v2.strategy.EntitySyncStrategy
import com.mahdiwafy.keyvault.provider.bitwarden.sync.v2.strategy.buildLocalItemMeta
import kotlin.time.Instant

/**
 * Sync strategy for Bitwarden organizations.
 *
 * Organizations are read-only from the client side. The server
 * revision date is set to [Instant.DISTANT_FUTURE] so that the
 * server version always wins in diff comparisons.
 */
class OrganizationSyncStrategy : EntitySyncStrategy<BitwardenOrganization, OrganizationEntity> {
    override fun toLocalItemMeta(entity: BitwardenOrganization): LocalItemMeta =
        buildLocalItemMeta(
            localId = entity.organizationId,
            service = entity.service,
            revisionDate = entity.revisionDate,
            deletedDate = entity.deletedDate,
            isMergeable = false,
        )

    override fun toServerItemMeta(entity: OrganizationEntity): ServerItemMeta =
        ServerItemMeta(
            id = entity.id,
            revisionDate = Instant.DISTANT_FUTURE,
            deletedDate = null,
        )
}
