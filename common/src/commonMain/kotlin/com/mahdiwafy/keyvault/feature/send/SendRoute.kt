package com.mahdiwafy.keyvault.feature.send

import androidx.compose.runtime.Composable
import com.mahdiwafy.keyvault.common.model.DSendFilter
import com.mahdiwafy.keyvault.feature.localization.TextHolder
import com.mahdiwafy.keyvault.feature.navigation.Route
import com.mahdiwafy.keyvault.feature.navigation.RouteDescriptor
import com.mahdiwafy.keyvault.feature.send.search.SendSort

data class SendRoute(
    val args: Args = Args(),
) : Route {
    override val descriptor
        get() = RouteDescriptor.SendList(
            title = args.appBar?.title,
            filter = args.filter,
            sortId = args.sort?.id,
            main = args.main,
            searchBy = args.searchBy.name,
            trash = args.trash,
            preselect = args.preselect,
            canAddSecrets = args.canAddSecrets,
        )

    data class Args(
        val appBar: AppBar? = null,
        val filter: DSendFilter? = null,
        val sort: SendSort? = null,
        val main: Boolean = false,
        val searchBy: SearchBy = SearchBy.ALL,
        /**
         * `true` to show only trashed items, `false` to show
         * only active items, `null` to show both.
         */
        val trash: Boolean? = false,
        val preselect: Boolean = true,
        val canAddSecrets: Boolean = true,
    ) {
        enum class SearchBy {
            ALL,
            PASSWORD,
        }

        val canAlwaysShowKeyboard: Boolean get() = appBar?.title == null

        val canQuickFilter: Boolean get() = appBar?.title == null

        data class AppBar(
            val title: String? = null,
            val subtitle: TextHolder? = null,
        )
    }

    @Composable
    override fun Content() {
        SendScreen(args)
    }
}
