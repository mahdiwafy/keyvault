package com.mahdiwafy.keyvault.common.usecase

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.core.store.bitwarden.OAuthAccount

/** Lists the folders or the KeePass databases that KeyVault created in Google Drive. */
interface ListGoogleDriveItems {
    operator fun invoke(
        request: Request,
    ): IO<List<Item>>

    data class Request(
        val account: OAuthAccount,
        val kind: Kind,
    )

    enum class Kind {
        /** The folders at the top of My Drive. */
        Folders,

        /** The KeePass databases, in any folder. */
        Databases,
    }

    data class Item(
        val id: String,
        val name: String,
        val parentId: String?,
        /** The name of the parent folder, if KeyVault can see it. */
        val parentName: String?,
    )
}
