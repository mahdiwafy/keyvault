package com.mahdiwafy.keyvault.feature.home.settings.component

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.mahdiwafy.keyvault.feature.home.settings.LocalSettingPaneComponents
import com.mahdiwafy.keyvault.feature.home.settings.environments.EnvironmentsRoute
import com.mahdiwafy.keyvault.feature.navigation.LocalNavigationController
import com.mahdiwafy.keyvault.feature.navigation.NavigationIntent
import com.mahdiwafy.keyvault.res.Res
import com.mahdiwafy.keyvault.res.environments_description
import com.mahdiwafy.keyvault.res.environments_title
import com.mahdiwafy.keyvault.ui.BetaBadge
import com.mahdiwafy.keyvault.ui.icons.ChevronIcon
import kotlinx.coroutines.flow.flowOf
import org.jetbrains.compose.resources.stringResource
import org.koin.core.scope.Scope

@Suppress("UnusedParameter") // Setting provider signature includes its composition scope.
fun settingEnvironmentsProvider(koinScope: Scope): SettingComponent = environmentsSettingProvider {
    flowOf(
        SettingIi(
            platformClasses = environmentsPlatformClasses,
            search = SettingIi.Search(
                group = "developer",
                tokens = listOf("environments", "env", "mcp"),
            ),
        ) {
            val navigation by rememberUpdatedState(LocalNavigationController.current)
            LocalSettingPaneComponents.current.KgAction(
                icon = Icons.Outlined.Code,
                title = { Text(stringResource(Res.string.environments_title)) },
                trailing = {
                    BetaBadge()
                    Spacer(
                        modifier = Modifier
                            .width(16.dp),
                    )
                    ChevronIcon()
                },
                onClick = { navigation.queue(NavigationIntent.NavigateToRoute(EnvironmentsRoute)) },
            )
        },
    )
}
