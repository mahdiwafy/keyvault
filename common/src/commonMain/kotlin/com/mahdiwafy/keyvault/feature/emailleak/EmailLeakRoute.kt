package com.mahdiwafy.keyvault.feature.emailleak

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.FactCheck
import androidx.compose.runtime.Composable
import com.mahdiwafy.keyvault.common.model.AccountId
import com.mahdiwafy.keyvault.feature.localization.wrap
import com.mahdiwafy.keyvault.feature.navigation.DialogRoute
import com.mahdiwafy.keyvault.feature.navigation.NavigationIntent
import com.mahdiwafy.keyvault.feature.navigation.state.TranslatorScope
import com.mahdiwafy.keyvault.res.Res
import com.mahdiwafy.keyvault.res.*
import com.mahdiwafy.keyvault.ui.FlatItemAction
import com.mahdiwafy.keyvault.ui.icons.icon

data class EmailLeakRoute(
    val args: Args,
) : DialogRoute {
    companion object {
        fun checkBreachesEmailActionOrNull(
            translator: TranslatorScope,
            accountId: AccountId,
            email: String,
            navigate: (NavigationIntent) -> Unit,
        ) = checkBreachesEmailAction(
            translator = translator,
            accountId = accountId,
            email = email,
            navigate = navigate,
        )

        fun checkBreachesEmailAction(
            translator: TranslatorScope,
            accountId: AccountId,
            email: String,
            navigate: (NavigationIntent) -> Unit,
        ) = FlatItemAction(
            id = "watchtower.checkEmailLeak",
            leading = icon(Icons.AutoMirrored.Outlined.FactCheck),
            title = Res.string.email_action_check_data_breach_title.wrap(),
            onClick = {
                val route = EmailLeakRoute(
                    args = Args(
                        accountId = accountId,
                        email = email,
                    ),
                )
                val intent = NavigationIntent.NavigateToRoute(route)
                navigate(intent)
            },
        )

        fun checkBreachesUsernameActionOrNull(
            translator: TranslatorScope,
            accountId: AccountId,
            username: String,
            navigate: (NavigationIntent) -> Unit,
        ) = checkBreachesUsernameAction(
            translator = translator,
            accountId = accountId,
            username = username,
            navigate = navigate,
        )

        fun checkBreachesUsernameAction(
            translator: TranslatorScope,
            accountId: AccountId,
            username: String,
            navigate: (NavigationIntent) -> Unit,
        ) = FlatItemAction(
            id = "watchtower.checkUsernameLeak",
            leading = icon(Icons.AutoMirrored.Outlined.FactCheck),
            title = Res.string.username_action_check_data_breach_title.wrap(),
            onClick = {
                val route = EmailLeakRoute(
                    args = Args(
                        accountId = accountId,
                        email = username,
                    ),
                )
                val intent = NavigationIntent.NavigateToRoute(route)
                navigate(intent)
            },
        )
    }

    data class Args(
        val accountId: AccountId,
        val email: String,
    )

    @Composable
    override fun Content() {
        EmailLeakScreen(
            args = args,
        )
    }
}
