package com.mahdiwafy.keyvault.feature.largetype

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.runtime.Composable
import com.mahdiwafy.keyvault.feature.localization.wrap
import com.mahdiwafy.keyvault.feature.navigation.DialogRoute
import com.mahdiwafy.keyvault.feature.navigation.NavigationIntent
import com.mahdiwafy.keyvault.feature.navigation.state.TranslatorScope
import com.mahdiwafy.keyvault.platform.CurrentPlatform
import com.mahdiwafy.keyvault.platform.Platform
import com.mahdiwafy.keyvault.res.Res
import com.mahdiwafy.keyvault.res.*
import com.mahdiwafy.keyvault.ui.FlatItemAction
import com.mahdiwafy.keyvault.ui.icons.KeyVaultLargeType
import com.mahdiwafy.keyvault.ui.icons.icon
import com.mahdiwafy.keyvault.ui.icons.iconSmall

data class LargeTypeRoute(
    val args: Args,
) : DialogRoute {
    companion object {
        fun showInLargeTypeActionOrNull(
            translator: TranslatorScope,
            text: String,
            colorize: Boolean = false,
            split: Boolean = false,
            navigate: (NavigationIntent) -> Unit,
        ) = if (text.length > 128) {
            null
        } else {
            showInLargeTypeAction(
                translator = translator,
                text = text,
                colorize = colorize,
                split = split,
                navigate = navigate,
            )
        }

        fun showInLargeTypeAction(
            translator: TranslatorScope,
            text: String,
            colorize: Boolean = false,
            split: Boolean = false,
            navigate: (NavigationIntent) -> Unit,
        ) = FlatItemAction(
            id = "largeType.show",
            leading = icon(Icons.Outlined.KeyVaultLargeType),
            title = Res.string.largetype_action_show_in_large_type_title.wrap(),
            onClick = {
                val route = LargeTypeRoute(
                    args = Args(
                        phrases = if (split) text.split(" ") else listOf(text),
                        colorize = colorize,
                    ),
                )
                val intent = NavigationIntent.NavigateToRoute(route)
                navigate(intent)
            },
        )

        fun showInLargeTypeActionAndLockOrNull(
            translator: TranslatorScope,
            text: String,
            colorize: Boolean = false,
            split: Boolean = false,
            navigate: (NavigationIntent) -> Unit,
        ) = if (text.length > 128 || CurrentPlatform !is Platform.Mobile) {
            null
        } else {
            showInLargeTypeAndLockAction(
                translator = translator,
                text = text,
                colorize = colorize,
                split = split,
                navigate = navigate,
            )
        }

        fun showInLargeTypeAndLockAction(
            translator: TranslatorScope,
            text: String,
            colorize: Boolean = false,
            split: Boolean = false,
            navigate: (NavigationIntent) -> Unit,
        ) = FlatItemAction(
            id = "largeType.showAndLock",
            leading = iconSmall(Icons.Outlined.KeyVaultLargeType, Icons.Filled.Lock),
            title = Res.string.largetype_action_show_in_large_type_and_lock_title.wrap(),
            onClick = {
                val intent = NavigationIntent.NavigateToLargeType(
                    phrases = if (split) text.split(" ") else listOf(text),
                    colorize = colorize,
                )
                navigate(intent)
            },
        )
    }

    data class Args(
        val phrases: List<String>,
        val colorize: Boolean,
    )

    @Composable
    override fun Content() {
        LargeTypeScreen(
            args = args,
        )
    }
}
