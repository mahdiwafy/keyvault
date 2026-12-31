package com.mahdiwafy.keyvault.feature.generator.emailrelay

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ForwardToInbox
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

object EmailRelayListRoute : Route {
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
        id = "emailRelay.list",
        leading = iconSmall(Icons.AutoMirrored.Outlined.ForwardToInbox),
        title = Res.string.emailrelay_list_header_title.wrap(),
        trailing = {
            ChevronIcon()
        },
        onClick = {
            val route = EmailRelayListRoute
            val intent = NavigationIntent.NavigateToRoute(route)
            navigate(intent)
        },
    )

    override val descriptor get() = RouteDescriptor.EmailRelayList

    @Composable
    override fun Content() {
        EmailRelayListScreen()
    }
}
