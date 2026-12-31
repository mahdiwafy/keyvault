package com.mahdiwafy.keyvault.feature.passkeys.directory

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.Key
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

object PasskeysServicesRoute : Route {
    const val ROUTER_NAME = "passkeys_services"

    suspend fun actionOrNull(
        translator: TranslatorScope,
        navigate: (NavigationIntent) -> Unit,
    ) = action(
        translator = translator,
        navigate = navigate,
    )

    suspend fun action(
        translator: TranslatorScope,
        navigate: (NavigationIntent) -> Unit,
    ) = FlatItemAction(
        id = "watchtower.passkeysServices",
        leading = iconSmall(Icons.Outlined.Folder, Icons.Outlined.Key),
        title = Res.string.passkeys_directory_title.wrap(),
        text = Res.string.passkeys_directory_text.wrap(),
        trailing = {
            ChevronIcon()
        },
        onClick = {
            val route = PasskeysServicesRoute
            val intent = NavigationIntent.NavigateToRoute(route)
            navigate(intent)
        },
    )

    override val descriptor get() = RouteDescriptor.PasskeysServices

    @Composable
    override fun Content() {
        PasskeysServicesScreen()
    }
}
