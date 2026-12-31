package com.mahdiwafy.keyvault.feature.justgetdata.directory

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBox
import androidx.compose.material.icons.outlined.Dataset
import androidx.compose.runtime.Composable
import com.mahdiwafy.keyvault.feature.localization.wrap
import com.mahdiwafy.keyvault.feature.navigation.NavigationIntent
import com.mahdiwafy.keyvault.feature.navigation.Route
import com.mahdiwafy.keyvault.feature.navigation.RouteDescriptor
import com.mahdiwafy.keyvault.feature.navigation.state.TranslatorScope
import com.mahdiwafy.keyvault.res.Res
import com.mahdiwafy.keyvault.res.*
import com.mahdiwafy.keyvault.ui.FlatItemAction
import com.mahdiwafy.keyvault.ui.icons.ChevronIcon
import com.mahdiwafy.keyvault.ui.icons.iconSmall

object JustGetMyDataServicesRoute : Route {
    const val ROUTER_NAME = "justgetmydata_services"

    fun actionOrNull(
        translator: TranslatorScope,
        navigate: (NavigationIntent) -> Unit,
    ) = action(
        translator = translator,
        navigate = navigate,
    )

    fun action(
        translator: TranslatorScope,
        navigate: (NavigationIntent) -> Unit,
    ) = FlatItemAction(
        id = "watchtower.justGetMyData",
        leading = iconSmall(Icons.Outlined.AccountBox, Icons.Outlined.Dataset),
        title = Res.string.uri_action_get_my_data_account_title.wrap(),
        trailing = {
            ChevronIcon()
        },
        onClick = {
            val route = JustGetMyDataServicesRoute
            val intent = NavigationIntent.NavigateToRoute(route)
            navigate(intent)
        },
    )

    override val descriptor get() = RouteDescriptor.JustGetMyDataServices

    @Composable
    override fun Content() {
        JustGetMyDataServicesScreen()
    }
}
