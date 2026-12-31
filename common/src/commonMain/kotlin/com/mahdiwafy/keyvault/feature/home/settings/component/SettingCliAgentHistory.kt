package com.mahdiwafy.keyvault.feature.home.settings.component

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.History
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import com.mahdiwafy.keyvault.common.model.CliAgentUsageHistoryClient
import com.mahdiwafy.keyvault.common.usecase.GetCliAgentUsageHistoryCount
import com.mahdiwafy.keyvault.common.usecase.NumberFormatter
import com.mahdiwafy.keyvault.feature.cliagent.history.CliAgentHistoryRoute
import com.mahdiwafy.keyvault.feature.home.settings.LocalSettingPaneComponents
import com.mahdiwafy.keyvault.feature.navigation.LocalNavigationController
import com.mahdiwafy.keyvault.feature.navigation.NavigationIntent
import com.mahdiwafy.keyvault.res.*
import com.mahdiwafy.keyvault.res.Res
import com.mahdiwafy.keyvault.ui.icons.ChevronIcon
import kotlinx.coroutines.flow.map
import org.jetbrains.compose.resources.stringResource
import org.koin.core.scope.Scope

fun settingCliHistoryProvider(
    koinScope: Scope,
) = cliSettingProvider {
    settingCliAgentHistoryProvider(
        client = CliAgentUsageHistoryClient.CLI,
        getCliAgentUsageHistoryCount = koinScope.get(),
        numberFormatter = koinScope.get(),
    )
}

fun settingEnvironmentsMcpHistoryProvider(
    koinScope: Scope,
) = environmentsSettingProvider {
    settingCliAgentHistoryProvider(
        client = CliAgentUsageHistoryClient.MCP,
        getCliAgentUsageHistoryCount = koinScope.get(),
        numberFormatter = koinScope.get(),
    )
}

fun settingEnvironmentsHistoryProvider(
    koinScope: Scope,
) = environmentsSettingProvider {
    settingCliAgentHistoryProvider(
        client = CliAgentUsageHistoryClient.ENV,
        getCliAgentUsageHistoryCount = koinScope.get(),
        numberFormatter = koinScope.get(),
    )
}

/** The request log of one [client] of the CLI agent. */
fun settingCliAgentHistoryProvider(
    client: CliAgentUsageHistoryClient,
    getCliAgentUsageHistoryCount: GetCliAgentUsageHistoryCount,
    numberFormatter: NumberFormatter,
): SettingComponent = getCliAgentUsageHistoryCount(client).map { count ->
    val badge = numberFormatter.formatCompactNumber(count)
    SettingIi(
        platformClasses = cliPlatformClasses,
        search = SettingIi.Search(
            group = "developer",
            tokens = listOf(
                client.name.lowercase(),
                "agent",
                "request",
                "log",
                "history",
                "audit",
            ),
        ),
    ) {
        val navigationController by rememberUpdatedState(LocalNavigationController.current)
        SettingCliAgentHistory(
            badge = badge,
            onClick = {
                val intent = NavigationIntent.NavigateToRoute(
                    route = CliAgentHistoryRoute(client = client),
                )
                navigationController.queue(intent)
            },
        )
    }
}

@Composable
private fun SettingCliAgentHistory(
    badge: String,
    onClick: (() -> Unit)?,
) {
    LocalSettingPaneComponents.current.KgAction(
        icon = Icons.Outlined.History,
        badge = badge,
        title = {
            Text(
                text = stringResource(Res.string.pref_item_agent_history_title),
            )
        },
        trailing = {
            ChevronIcon()
        },
        onClick = onClick,
    )
}
