package com.mahdiwafy.keyvault.feature.home.vault

import kotlin.jvm.JvmName

import com.mahdiwafy.keyvault.common.model.DAccount
import com.mahdiwafy.keyvault.common.model.DCollection
import com.mahdiwafy.keyvault.common.model.DFilter
import com.mahdiwafy.keyvault.common.model.DFolder
import com.mahdiwafy.keyvault.common.model.DOrganization
import com.mahdiwafy.keyvault.feature.home.vault.VaultRoute.Args
import com.mahdiwafy.keyvault.feature.home.vault.search.sort.Sort
import com.mahdiwafy.keyvault.feature.localization.TextHolder
import com.mahdiwafy.keyvault.feature.navigation.Route
import com.mahdiwafy.keyvault.res.Res
import com.mahdiwafy.keyvault.res.account
import com.mahdiwafy.keyvault.res.accounts
import com.mahdiwafy.keyvault.res.collection
import com.mahdiwafy.keyvault.res.collections
import com.mahdiwafy.keyvault.res.folder
import com.mahdiwafy.keyvault.res.folders
import com.mahdiwafy.keyvault.res.organization
import com.mahdiwafy.keyvault.res.organizations
import com.mahdiwafy.keyvault.res.tag
import com.mahdiwafy.keyvault.res.tags
import com.mahdiwafy.keyvault.res.watchtower_header_title

interface VaultRouteFactory {
    fun create(
        args: VaultRoute.Args,
    ): Route
}

object VaultRouteFactoryDefault : VaultRouteFactory {
    override fun create(
        args: VaultRoute.Args,
    ): Route {
        return VaultRoute(
            args = args,
        )
    }
}

//
// Account
//

fun VaultRouteFactory.by(account: DAccount) = by(
    accounts = listOf(account),
)

@JvmName("byAccounts")
fun VaultRouteFactory.by(accounts: Collection<DAccount>) = create(
    args = Args(
        appBar = Args.AppBar(
            title = accounts.joinToString { it.username ?: it.host },
            subtitle = if (accounts.size > 1) {
                TextHolder.Res(Res.string.accounts)
            } else {
                TextHolder.Res(Res.string.account)
            },
        ),
        filter = DFilter.Or(
            filters = accounts
                .map { account ->
                    DFilter.ById(
                        id = account.accountId(),
                        what = DFilter.ById.What.ACCOUNT,
                    )
                },
        ),
        preselect = false,
        canAddSecrets = false,
    ),
)

//
// Organization
//

fun VaultRouteFactory.by(organization: DOrganization) = by(
    organizations = listOf(organization),
)

@JvmName("byOrganizations")
fun VaultRouteFactory.by(organizations: Collection<DOrganization>) = create(
    args = Args(
        appBar = Args.AppBar(
            title = organizations.joinToString { it.name },
            subtitle = if (organizations.size > 1) {
                TextHolder.Res(Res.string.organizations)
            } else {
                TextHolder.Res(Res.string.organization)
            },
        ),
        filter = DFilter.Or(
            filters = organizations
                .map { organization ->
                    DFilter.And(
                        filters = listOf(
                            DFilter.ById(
                                id = organization.accountId,
                                what = DFilter.ById.What.ACCOUNT,
                            ),
                            DFilter.ById(
                                id = organization.id,
                                what = DFilter.ById.What.ORGANIZATION,
                            ),
                        ),
                    )
                },
        ),
        preselect = false,
        canAddSecrets = false,
    ),
)

//
// Collection
//

fun VaultRouteFactory.by(collection: DCollection) = by(
    collections = listOf(collection),
)

@JvmName("byCollections")
fun VaultRouteFactory.by(collections: Collection<DCollection>) = create(
    args = Args(
        appBar = Args.AppBar(
            title = collections.joinToString { it.name },
            subtitle = if (collections.size > 1) {
                TextHolder.Res(Res.string.collections)
            } else {
                TextHolder.Res(Res.string.collection)
            },
        ),
        filter = DFilter.Or(
            filters = collections
                .map { collection ->
                    DFilter.And(
                        filters = listOf(
                            DFilter.ById(
                                id = collection.accountId,
                                what = DFilter.ById.What.ACCOUNT,
                            ),
                            DFilter.ById(
                                id = collection.id,
                                what = DFilter.ById.What.COLLECTION,
                            ),
                        ),
                    )
                },
        ),
        preselect = false,
        canAddSecrets = false,
    ),
)

//
// Folder
//

fun VaultRouteFactory.by(folder: DFolder) = by(
    folders = listOf(folder),
)

@JvmName("byFolders")
fun VaultRouteFactory.by(folders: Collection<DFolder>) = create(
    args = Args(
        appBar = Args.AppBar(
            title = folders.joinToString { it.name },
            subtitle = if (folders.size > 1) {
                TextHolder.Res(Res.string.folders)
            } else {
                TextHolder.Res(Res.string.folder)
            },
        ),
        filter = DFilter.Or(
            filters = folders
                .map { folder ->
                    DFilter.And(
                        filters = listOf(
                            DFilter.ById(
                                id = folder.accountId,
                                what = DFilter.ById.What.ACCOUNT,
                            ),
                            DFilter.ById(
                                id = folder.id,
                                what = DFilter.ById.What.FOLDER,
                            ),
                        ),
                    )
                },
        ),
        preselect = false,
        canAddSecrets = false,
    ),
)

//
// Tag
//

fun VaultRouteFactory.by(tag: String) = by(
    tags = listOf(tag),
)

@JvmName("byTags")
fun VaultRouteFactory.by(tags: Collection<String>) = create(
    args = Args(
        appBar = Args.AppBar(
            title = tags.joinToString { it },
            subtitle = if (tags.size > 1) {
                TextHolder.Res(Res.string.tags)
            } else {
                TextHolder.Res(Res.string.tag)
            },
        ),
        filter = DFilter.Or(
            filters = tags
                .map { tag ->
                    DFilter.ById(
                        id = tag,
                        what = DFilter.ById.What.TAG,
                    )
                },
        ),
        preselect = false,
        canAddSecrets = false,
    ),
)

//
// Watchtower
//

fun VaultRouteFactory.watchtower(
    title: String,
    subtitle: String?,
    filter: DFilter? = null,
    trash: Boolean? = false,
    sort: Sort? = null,
    searchBy: Args.SearchBy = Args.SearchBy.ALL,
) = create(
    args = Args(
        appBar = Args.AppBar(
            title = title,
            subtitle = subtitle?.let(TextHolder::Value)
                ?: TextHolder.Res(Res.string.watchtower_header_title),
        ),
        filter = filter,
        sort = sort,
        trash = trash,
        archive = if (trash == true) null else false,
        searchBy = searchBy,
        preselect = false,
        canAddSecrets = false,
    ),
)
