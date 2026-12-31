package com.mahdiwafy.keyvault.feature.home.settings.component

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.History
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import com.mahdiwafy.keyvault.common.usecase.GetGpgUsageHistoryCount
import com.mahdiwafy.keyvault.common.usecase.NumberFormatter
import com.mahdiwafy.keyvault.feature.gpgagent.history.GpgAgentHistoryRoute
import com.mahdiwafy.keyvault.feature.home.settings.LocalSettingPaneComponents
import com.mahdiwafy.keyvault.feature.navigation.LocalNavigationController
import com.mahdiwafy.keyvault.feature.navigation.NavigationIntent
import com.mahdiwafy.keyvault.platform.Platform
import com.mahdiwafy.keyvault.res.*
import com.mahdiwafy.keyvault.res.Res
import com.mahdiwafy.keyvault.ui.icons.ChevronIcon
import kotlinx.coroutines.flow.map
import org.jetbrains.compose.resources.stringResource
import org.koin.core.scope.Scope

fun settingGpgAgentHistoryProvider(
    koinScope: Scope,
) = settingGpgAgentHistoryProvider(
    getGpgUsageHistoryCount = koinScope.get(),
    numberFormatter = koinScope.get(),
)

fun settingGpgAgentHistoryProvider(
    getGpgUsageHistoryCount: GetGpgUsageHistoryCount,
    numberFormatter: NumberFormatter,
): SettingComponent = getGpgUsageHistoryCount().map { count ->
    val badge = numberFormatter.formatCompactNumber(count)
    SettingIi(
        platformClasses = listOf(
            Platform.Mobile.Android::class,
            Platform.Desktop.Linux::class,
            Platform.Desktop.MacOS::class,
            Platform.Desktop.Windows::class,
            Platform.Desktop.Other::class,
        ),
        search = SettingIi.Search(
            group = "security",
            tokens = listOf(
                "gpg",
                "gnupg",
                "git",
                "agent",
                "history",
                "usage",
                "audit",
            ),
        ),
    ) {
        val navigationController by rememberUpdatedState(LocalNavigationController.current)
        SettingGpgAgentHistory(
            badge = badge,
            onClick = {
                val intent = NavigationIntent.NavigateToRoute(
                    route = GpgAgentHistoryRoute(),
                )
                navigationController.queue(intent)
            },
        )
    }
}

@Composable
private fun SettingGpgAgentHistory(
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
