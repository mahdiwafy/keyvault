package com.mahdiwafy.keyvault.feature.passwordmemory

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Psychology
import androidx.compose.runtime.Composable
import com.mahdiwafy.keyvault.feature.localization.wrap
import com.mahdiwafy.keyvault.feature.navigation.DialogRoute
import com.mahdiwafy.keyvault.feature.navigation.NavigationIntent
import com.mahdiwafy.keyvault.feature.navigation.RouteDescriptor
import com.mahdiwafy.keyvault.res.Res
import com.mahdiwafy.keyvault.res.password_action_test_memory_title
import com.mahdiwafy.keyvault.ui.FlatItemAction
import com.mahdiwafy.keyvault.ui.icons.icon

data class PasswordMemoryRoute(
    val args: Args,
) : DialogRoute {
    override val descriptor get() = RouteDescriptor.PasswordMemory

    data class Args(
        val password: String,
    )

    companion object {
        fun testPasswordMemoryActionOrNull(
            password: String,
            navigate: (NavigationIntent) -> Unit,
        ): FlatItemAction? = password
            .takeIf { it.isNotEmpty() }
            ?.let {
                FlatItemAction(
                    id = "cipher.password.testMemory",
                    leading = icon(Icons.Outlined.Psychology),
                    title = Res.string.password_action_test_memory_title.wrap(),
                    onClick = {
                        val route = PasswordMemoryRoute(
                            args = Args(
                                password = password,
                            ),
                        )
                        navigate(NavigationIntent.NavigateToRoute(route))
                    },
                )
            }
    }

    @Composable
    override fun Content() {
        PasswordMemoryScreen(
            args = args,
        )
    }
}
