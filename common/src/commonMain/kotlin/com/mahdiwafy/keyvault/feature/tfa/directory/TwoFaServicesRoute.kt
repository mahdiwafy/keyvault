package com.mahdiwafy.keyvault.feature.tfa.directory

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Folder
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
import com.mahdiwafy.keyvault.ui.icons.KeyVaultTwoFa
import com.mahdiwafy.keyvault.ui.icons.iconSmall

object TwoFaServicesRoute : Route {
    const val ROUTER_NAME = "twofa_services"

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
        id = "watchtower.twoFaServices",
        leading = iconSmall(Icons.Outlined.Folder, Icons.Outlined.KeyVaultTwoFa),
        title = Res.string.tfa_directory_title.wrap(),
        text = Res.string.tfa_directory_text.wrap(),
        trailing = {
            ChevronIcon()
        },
        onClick = {
            val route = TwoFaServicesRoute
            val intent = NavigationIntent.NavigateToRoute(route)
            navigate(intent)
        },
    )

    override val descriptor get() = RouteDescriptor.TwoFaServices

    @Composable
    override fun Content() {
        TwoFaServicesScreen()
    }
}
