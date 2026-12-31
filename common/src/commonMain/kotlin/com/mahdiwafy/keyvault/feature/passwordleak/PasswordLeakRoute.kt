package com.mahdiwafy.keyvault.feature.passwordleak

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

data class PasswordLeakRoute(
    val args: Args,
) : DialogRoute {
    companion object {
        suspend fun checkBreachesPasswordActionOrNull(
            translator: TranslatorScope,
            password: String,
            navigate: (NavigationIntent) -> Unit,
        ) = checkBreachesPasswordAction(
            translator = translator,
            password = password,
            navigate = navigate,
        )

        suspend fun checkBreachesPasswordAction(
            translator: TranslatorScope,
            password: String,
            navigate: (NavigationIntent) -> Unit,
        ) = FlatItemAction(
            id = "watchtower.checkPasswordLeak",
            leading = icon(Icons.AutoMirrored.Outlined.FactCheck),
            title = Res.string.password_action_check_data_breach_title.wrap(),
            onClick = {
                val route = PasswordLeakRoute(
                    args = Args(
                        password = password,
                    ),
                )
                val intent = NavigationIntent.NavigateToRoute(route)
                navigate(intent)
            },
        )
    }

    data class Args(
        val password: String,
    )

    @Composable
    override fun Content() {
        PasswordLeakScreen(
            args = args,
        )
    }
}
