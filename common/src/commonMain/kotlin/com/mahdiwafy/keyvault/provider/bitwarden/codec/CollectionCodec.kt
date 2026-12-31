package com.mahdiwafy.keyvault.provider.bitwarden.codec

import com.mahdiwafy.keyvault.core.store.bitwarden.BitwardenCollection
import com.mahdiwafy.keyvault.core.store.bitwarden.BitwardenService
import com.mahdiwafy.keyvault.provider.bitwarden.crypto.FieldCrypto
import com.mahdiwafy.keyvault.provider.bitwarden.entity.CollectionEntity
import kotlin.time.Clock

fun BitwardenCollection.Companion.encrypted(
    accountId: String,
    entity: CollectionEntity,
) = kotlin.run {
    val collectionRevision = Clock.System.now()
    val service = BitwardenService(
        remote = BitwardenService.Remote(
            id = entity.id,
            revisionDate = collectionRevision,
            deletedDate = null, // can not be trashed
        ),
        deleted = false,
        version = BitwardenService.VERSION,
    )
    BitwardenCollection(
        accountId = accountId,
        collectionId = entity.id,
        externalId = entity.externalId,
        organizationId = entity.organizationId,
        revisionDate = collectionRevision,
        // service fields
        service = service,
        // common
        name = entity.name,
        hidePasswords = entity.hidePasswords,
        readOnly = entity.readOnly,
    )
}

fun BitwardenCollection.transform(
    crypto: FieldCrypto,
) = copy(
    name = crypto.transformString(name),
)
