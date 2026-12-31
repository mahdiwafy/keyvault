package com.mahdiwafy.keyvault.feature.home.settings.component

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Biotech
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import com.mahdiwafy.keyvault.feature.home.settings.KgAction
import com.mahdiwafy.keyvault.feature.home.settings.LocalSettingPaneComponents
import com.mahdiwafy.keyvault.feature.home.settings.experimental.ExperimentalSettingsRoute
import com.mahdiwafy.keyvault.feature.navigation.LocalNavigationController
import com.mahdiwafy.keyvault.feature.navigation.NavigationIntent
import com.mahdiwafy.keyvault.res.*
import com.mahdiwafy.keyvault.res.Res
import com.mahdiwafy.keyvault.ui.icons.ChevronIcon
import kotlinx.coroutines.flow.flowOf
import org.jetbrains.compose.resources.stringResource
import org.koin.core.scope.Scope

fun settingExperimentalProvider(
    koinScope: Scope,
) = settingExperimentalProvider()

fun settingExperimentalProvider(): SettingComponent = kotlin.run {
    val item = SettingIi {
        val navigationController by rememberUpdatedState(LocalNavigationController.current)
        SettingExperimental(
            onClick = {
                val intent = NavigationIntent.NavigateToRoute(
                    route = ExperimentalSettingsRoute,
                )
                navigationController.queue(intent)
            },
        )
    }
    flowOf(item)
}

@Composable
private fun SettingExperimental(
    onClick: (() -> Unit)?,
) {
    LocalSettingPaneComponents.current.KgAction(
        icon = Icons.Outlined.Biotech,
        trailing = {
            ChevronIcon()
        },
        title = stringResource(Res.string.pref_item_experimental_title),
        onClick = onClick,
    )
}
