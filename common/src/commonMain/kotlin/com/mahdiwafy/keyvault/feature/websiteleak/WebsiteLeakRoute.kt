package com.mahdiwafy.keyvault.feature.websiteleak

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.FactCheck
import androidx.compose.runtime.Composable
import com.mahdiwafy.keyvault.feature.localization.wrap
import com.mahdiwafy.keyvault.feature.navigation.DialogRoute
import com.mahdiwafy.keyvault.feature.navigation.NavigationIntent
import com.mahdiwafy.keyvault.feature.navigation.state.TranslatorScope
import com.mahdiwafy.keyvault.res.Res
import com.mahdiwafy.keyvault.res.*
import com.mahdiwafy.keyvault.ui.FlatItemAction
import com.mahdiwafy.keyvault.ui.icons.icon

data class WebsiteLeakRoute(
    val args: Args,
) : DialogRoute {
    companion object {
        suspend fun checkBreachesWebsiteActionOrNull(
            translator: TranslatorScope,
            host: String,
            navigate: (NavigationIntent) -> Unit,
        ) = checkBreachesWebsiteAction(
            translator = translator,
            host = host,
            navigate = navigate,
        )

        suspend fun checkBreachesWebsiteAction(
            translator: TranslatorScope,
            host: String,
            navigate: (NavigationIntent) -> Unit,
        ) = FlatItemAction(
            id = "watchtower.checkWebsiteLeak",
            leading = icon(Icons.AutoMirrored.Outlined.FactCheck),
            title = Res.string.website_action_check_data_breach_title.wrap(),
            onClick = {
                val route = WebsiteLeakRoute(
                    args = Args(
                        host = host,
                    ),
                )
                val intent = NavigationIntent.NavigateToRoute(route)
                navigate(intent)
            },
        )
    }

    data class Args(
        val host: String,
    )

    @Composable
    override fun Content() {
        WebsiteLeakScreen(
            args = args,
        )
    }
}
