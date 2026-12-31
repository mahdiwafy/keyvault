package com.mahdiwafy.keyvault.feature.home.settings.component

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material.icons.Icons
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.mahdiwafy.keyvault.common.usecase.GetSshAgentFilter
import com.mahdiwafy.keyvault.feature.home.settings.LocalSettingPaneComponents
import com.mahdiwafy.keyvault.feature.navigation.LocalNavigationController
import com.mahdiwafy.keyvault.feature.navigation.NavigationIntent
import com.mahdiwafy.keyvault.feature.sshagent.filter.SshAgentFiltersRoute
import com.mahdiwafy.keyvault.platform.CurrentPlatform
import com.mahdiwafy.keyvault.platform.Platform
import com.mahdiwafy.keyvault.platform.util.hasWatch
import com.mahdiwafy.keyvault.res.*
import com.mahdiwafy.keyvault.res.Res
import com.mahdiwafy.keyvault.ui.MediumEmphasisAlpha
import com.mahdiwafy.keyvault.ui.icons.ChevronIcon
import com.mahdiwafy.keyvault.ui.icons.KeyVaultCipherFilter
import com.mahdiwafy.keyvault.ui.theme.combineAlpha
import kotlinx.coroutines.flow.map
import org.jetbrains.compose.resources.stringResource
import org.koin.core.scope.Scope

fun settingSshAgentFiltersProvider(
    koinScope: Scope,
) = settingSshAgentFiltersProvider(
    getSshAgentFilter = koinScope.get(),
)

fun settingSshAgentFiltersProvider(
    getSshAgentFilter: GetSshAgentFilter,
): SettingComponent = getSshAgentFilter().map { filter ->
    // I can not imagine many people running the
    // SSH agent on their watch.
    if (CurrentPlatform.hasWatch()) {
        return@map null
    }

    val active = filter.normalize().isActive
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
                "ssh",
                "git",
                "agent",
                "filter",
                "key",
                "keys",
            ),
        ),
    ) {
        val navigationController by rememberUpdatedState(LocalNavigationController.current)
        SettingSshAgentFilters(
            active = active,
            onClick = {
                val intent = NavigationIntent.NavigateToRoute(
                    route = SshAgentFiltersRoute,
                )
                navigationController.queue(intent)
            },
        )
    }
}

@Composable
private fun SettingSshAgentFilters(
    active: Boolean,
    onClick: (() -> Unit)?,
) {
    LocalSettingPaneComponents.current.KgAction(
        icon = Icons.Outlined.KeyVaultCipherFilter,
        title = {
            Text(
                text = stringResource(Res.string.agent_filters_title, stringResource(Res.string.protocol_ssh)),
            )
        },
        text = {
            Column {
                Text(
                    text = stringResource(
                        if (active) {
                            Res.string.pref_item_agent_filters_summary_active
                        } else {
                            Res.string.pref_item_agent_filters_summary_all
                        },
                    ),
                )
                Spacer(
                    modifier = Modifier
                        .height(8.dp),
                )
                Text(
                    color = LocalContentColor.current
                        .combineAlpha(MediumEmphasisAlpha),
                    style = MaterialTheme.typography.bodySmall,
                    text = stringResource(
                        Res.string.pref_item_agent_filters_text,
                        stringResource(Res.string.protocol_ssh),
                    ),
                )
            }
        },
        trailing = {
            ChevronIcon()
        },
        onClick = onClick,
    )
}
