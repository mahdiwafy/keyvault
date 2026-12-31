package com.mahdiwafy.keyvault.feature.home.vault.folders

import androidx.compose.runtime.Composable
import com.mahdiwafy.keyvault.common.model.DFilter
import com.mahdiwafy.keyvault.feature.navigation.Route
import com.mahdiwafy.keyvault.feature.navigation.RouteDescriptor

data class FoldersRoute(
    val args: Args,
) : Route {
    data class Args(
        val filter: DFilter? = null,
        val empty: Boolean = false,
        val parent: Parent? = null,
    ) {
        data class Parent(
            val accountId: String,
            val folderId: String,
        )
    }

    override val descriptor get() = RouteDescriptor.Folders(
        filter = args.filter,
        empty = args.empty,
        parent = args.parent?.let {
            RouteDescriptor.Folders.Parent(accountId = it.accountId, folderId = it.folderId)
        },
    )

    @Composable
    override fun Content() {
        FoldersScreen(
            args = args,
        )
    }
}

fun RouteDescriptor.Folders.toFoldersRouteArgs() = FoldersRoute.Args(
    filter = filter,
    empty = empty,
    parent = parent?.let {
        FoldersRoute.Args.Parent(accountId = it.accountId, folderId = it.folderId)
    },
)
