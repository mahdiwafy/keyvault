package com.mahdiwafy.keyvault.provider.bitwarden.mapper

import com.mahdiwafy.keyvault.common.model.DCollection
import com.mahdiwafy.keyvault.common.model.isCollectionHidden
import com.mahdiwafy.keyvault.core.store.bitwarden.BitwardenCollection

fun BitwardenCollection.toDomain(
    revision: Long = 0L,
): DCollection {
    return DCollection(
        id = collectionId,
        externalId = externalId,
        organizationId = organizationId,
        accountId = accountId,
        revisionDate = revisionDate,
        name = name,
        readOnly = readOnly,
        hidePasswords = hidePasswords,
        hidden = isCollectionHidden(organizationId),
        revision = revision,
    )
}
