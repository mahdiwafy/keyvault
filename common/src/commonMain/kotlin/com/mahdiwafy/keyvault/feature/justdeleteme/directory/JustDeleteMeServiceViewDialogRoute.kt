package com.mahdiwafy.keyvault.feature.justdeleteme.directory

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBox
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.runtime.Composable
import com.mahdiwafy.keyvault.common.service.justdeleteme.JustDeleteMeServiceInfo
import com.mahdiwafy.keyvault.feature.localization.wrap
import com.mahdiwafy.keyvault.feature.navigation.DialogRoute
import com.mahdiwafy.keyvault.feature.navigation.NavigationIntent
import com.mahdiwafy.keyvault.feature.navigation.state.TranslatorScope
import com.mahdiwafy.keyvault.res.Res
import com.mahdiwafy.keyvault.res.*
import com.mahdiwafy.keyvault.ui.FlatItemAction
import com.mahdiwafy.keyvault.ui.icons.iconSmall

data class JustDeleteMeServiceViewDialogRoute(
    val args: Args,
) : DialogRoute {
    companion object {
        fun actionOrNull(
            translator: TranslatorScope,
            justDeleteMe: JustDeleteMeServiceInfo,
            navigate: (NavigationIntent) -> Unit,
        ) = action(
            translator = translator,
            justDeleteMe = justDeleteMe,
            navigate = navigate,
        )

        fun action(
            translator: TranslatorScope,
            justDeleteMe: JustDeleteMeServiceInfo,
            navigate: (NavigationIntent) -> Unit,
        ) = FlatItemAction(
            id = "justDeleteMe.service.view",
            leading = iconSmall(Icons.Outlined.AccountBox, Icons.Outlined.Delete),
            title = Res.string.uri_action_how_to_delete_account_title.wrap(),
            onClick = {
                val route = JustDeleteMeServiceViewDialogRoute(
                    args = Args(
                        justDeleteMe = justDeleteMe,
                    ),
                )
                val intent = NavigationIntent.NavigateToRoute(route)
                navigate(intent)
            },
        )
    }

    data class Args(
        val justDeleteMe: JustDeleteMeServiceInfo,
    )

    @Composable
    override fun Content() {
        JustDeleteMeDialogScreen(
            args = args,
        )
    }
}
