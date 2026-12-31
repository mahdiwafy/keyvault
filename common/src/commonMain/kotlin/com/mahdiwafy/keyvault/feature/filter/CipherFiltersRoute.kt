package com.mahdiwafy.keyvault.feature.filter

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.FilterAlt
import androidx.compose.material.icons.outlined.FilterList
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
import com.mahdiwafy.keyvault.ui.icons.KeyVaultCipherFilter
import com.mahdiwafy.keyvault.ui.icons.iconSmall

object CipherFiltersRoute : Route {
    const val ROUTER_NAME = "cipher_filters"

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
        id = "cipherFilters.action",
        leading = iconSmall(Icons.Outlined.KeyVaultCipherFilter),
        title = Res.string.customfilters_header_title.wrap(),
        trailing = {
            ChevronIcon()
        },
        onClick = {
            val route = CipherFiltersRoute
            val intent = NavigationIntent.NavigateToRoute(route)
            navigate(intent)
        },
    )

    override val descriptor get() = RouteDescriptor.CipherFilters

    @Composable
    override fun Content() {
        CipherFiltersScreen()
    }
}
