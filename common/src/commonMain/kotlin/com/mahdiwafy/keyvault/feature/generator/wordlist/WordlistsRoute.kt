package com.mahdiwafy.keyvault.feature.generator.wordlist

import androidx.compose.material.icons.Icons
import androidx.compose.runtime.Composable
import com.mahdiwafy.keyvault.feature.localization.wrap
import com.mahdiwafy.keyvault.feature.navigation.NavigationIntent
import com.mahdiwafy.keyvault.feature.navigation.Route
import com.mahdiwafy.keyvault.feature.navigation.state.TranslatorScope
import com.mahdiwafy.keyvault.res.Res
import com.mahdiwafy.keyvault.res.*
import com.mahdiwafy.keyvault.ui.FlatItemAction
import com.mahdiwafy.keyvault.ui.icons.ChevronIcon
import com.mahdiwafy.keyvault.ui.icons.KeyVaultWordlist
import com.mahdiwafy.keyvault.ui.icons.iconSmall

object WordlistsRoute : Route {
    const val ROUTER_NAME = "wordlists"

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
        id = "wordlist.list",
        leading = iconSmall(Icons.Outlined.KeyVaultWordlist),
        title = Res.string.wordlist_list_header_title.wrap(),
        trailing = {
            ChevronIcon()
        },
        onClick = {
            val route = WordlistsRoute
            val intent = NavigationIntent.NavigateToRoute(route)
            navigate(intent)
        },
    )

    @Composable
    override fun Content() {
        WordlistsScreen()
    }
}
