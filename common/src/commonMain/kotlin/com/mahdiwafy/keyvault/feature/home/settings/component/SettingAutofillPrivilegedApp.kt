package com.mahdiwafy.keyvault.feature.home.settings.component

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Apps
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import com.mahdiwafy.keyvault.feature.home.settings.KgAction
import com.mahdiwafy.keyvault.feature.home.settings.LocalSettingPaneComponents
import com.mahdiwafy.keyvault.feature.navigation.LocalNavigationController
import com.mahdiwafy.keyvault.feature.navigation.NavigationIntent
import com.mahdiwafy.keyvault.feature.privilegedapp.PrivilegedAppListRouteFactory
import com.mahdiwafy.keyvault.res.*
import com.mahdiwafy.keyvault.res.Res
import com.mahdiwafy.keyvault.ui.icons.ChevronIcon
import com.mahdiwafy.keyvault.ui.icons.KeyVaultWebsite
import kotlinx.coroutines.flow.flowOf
import org.jetbrains.compose.resources.stringResource
import org.koin.core.scope.Scope

fun settingAutofillPrivilegedAppProvider(
    koinScope: Scope,
) = settingAutofillPrivilegedAppProvider(
    privilegedAppListRouteFactory = koinScope.get(),
)

fun settingAutofillPrivilegedAppProvider(
    privilegedAppListRouteFactory: PrivilegedAppListRouteFactory,
): SettingComponent = run {
    val item = SettingIi(
        search = SettingIi.Search(
            group = "autofill",
            tokens = listOf(
                "autofill",
                "save",
            ),
        ),
    ) {
        val navigationController by rememberUpdatedState(LocalNavigationController.current)
        SettingAutofillPrivilegedApp(
            onClick = {
                val intent = NavigationIntent.NavigateToRoute(
                    route = privilegedAppListRouteFactory.create(),
                )
                navigationController.queue(intent)
            },
        )
    }
    flowOf(item)
}

@Composable
private fun SettingAutofillPrivilegedApp(
    onClick: (() -> Unit)?,
) {
    LocalSettingPaneComponents.current.KgAction(
        icon = Icons.Outlined.Apps,
        subIcon = Icons.Outlined.KeyVaultWebsite,
        title = stringResource(Res.string.pref_item_autofill_privileged_apps_title),
        text = stringResource(Res.string.pref_item_autofill_privileged_apps_text),
        trailing = {
            ChevronIcon()
        },
        onClick = onClick,
    )
}
