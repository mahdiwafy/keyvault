package com.mahdiwafy.keyvault.provider.bitwarden.codec

import com.mahdiwafy.keyvault.core.store.bitwarden.BitwardenFolder
import com.mahdiwafy.keyvault.core.store.bitwarden.BitwardenService
import com.mahdiwafy.keyvault.provider.bitwarden.crypto.FieldCrypto
import com.mahdiwafy.keyvault.provider.bitwarden.entity.FolderEntity

fun BitwardenFolder.Companion.encrypted(
    accountId: String,
    folderId: String,
    entity: FolderEntity,
) = kotlin.run {
    val service = BitwardenService(
        remote = BitwardenService.Remote(
            id = entity.id,
            revisionDate = entity.revisionDate,
            deletedDate = null, // can not be trashed
        ),
        deleted = false,
        version = BitwardenService.VERSION,
    )
    BitwardenFolder(
        accountId = accountId,
        folderId = folderId,
        revisionDate = entity.revisionDate,
        // service fields
        service = service,
        // common
        name = entity.name,
    )
}

fun BitwardenFolder.transform(
    crypto: FieldCrypto,
) = copy(
    // common
    name = crypto.transformString(name),
)
