package com.mahdiwafy.keyvault.feature.home.settings.component

import androidx.compose.material.icons.Icons
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import com.mahdiwafy.keyvault.common.io.launchIn
import com.mahdiwafy.keyvault.common.model.AgentStatus
import com.mahdiwafy.keyvault.common.usecase.GetSshAgent
import com.mahdiwafy.keyvault.common.usecase.GetSshAgentStatus
import com.mahdiwafy.keyvault.common.usecase.PutSshAgent
import com.mahdiwafy.keyvault.common.usecase.WindowCoroutineScope
import com.mahdiwafy.keyvault.feature.home.settings.LocalSettingPaneComponents
import com.mahdiwafy.keyvault.platform.CurrentPlatform
import com.mahdiwafy.keyvault.platform.Platform
import com.mahdiwafy.keyvault.platform.util.hasWatch
import com.mahdiwafy.keyvault.res.*
import com.mahdiwafy.keyvault.res.Res
import com.mahdiwafy.keyvault.ui.icons.KeyVaultSshKey
import kotlinx.coroutines.flow.combine
import org.jetbrains.compose.resources.stringResource
import org.koin.core.scope.Scope

fun settingSshAgentProvider(
    koinScope: Scope,
) = settingSshAgentProvider(
    getSshAgent = koinScope.get(),
    getSshAgentStatus = koinScope.get(),
    putSshAgent = koinScope.get(),
    windowCoroutineScope = koinScope.get(),
)

fun settingSshAgentProvider(
    getSshAgent: GetSshAgent,
    getSshAgentStatus: GetSshAgentStatus,
    putSshAgent: PutSshAgent,
    windowCoroutineScope: WindowCoroutineScope,
): SettingComponent = combine(
    getSshAgent(),
    getSshAgentStatus(),
) { sshAgent, sshAgentStatus ->
    // I can not imagine many people running the
    // SSH agent on their watch.
    if (CurrentPlatform.hasWatch()) {
        return@combine null
    }

    val onCheckedChange = { shouldSshAgent: Boolean ->
        putSshAgent(shouldSshAgent)
            .launchIn(windowCoroutineScope)
        Unit
    }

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
            ),
        ),
    ) {
        SettingSshAgent(
            checked = sshAgent,
            status = sshAgentStatus,
            onCheckedChange = onCheckedChange,
        )
    }
}

@Composable
private fun SettingSshAgent(
    checked: Boolean,
    status: AgentStatus,
    onCheckedChange: ((Boolean) -> Unit)?,
) {
    LocalSettingPaneComponents.current.KgSwitch(
        icon = Icons.Outlined.KeyVaultSshKey,
        title = {
            Text(
                text = stringResource(Res.string.agent_title, stringResource(Res.string.protocol_ssh)),
            )
        },
        text = {
            AgentStatusText(
                status = status,
            )
        },
        checked = checked,
        onCheckedChange = onCheckedChange,
    )
}
