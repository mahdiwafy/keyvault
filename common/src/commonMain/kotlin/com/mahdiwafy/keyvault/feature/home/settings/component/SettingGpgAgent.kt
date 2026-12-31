package com.mahdiwafy.keyvault.feature.home.settings.component

import androidx.compose.material.icons.Icons
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import com.mahdiwafy.keyvault.common.io.launchIn
import com.mahdiwafy.keyvault.common.model.AgentStatus
import com.mahdiwafy.keyvault.common.usecase.GetGpgAgent
import com.mahdiwafy.keyvault.common.usecase.GetGpgAgentStatus
import com.mahdiwafy.keyvault.common.usecase.PutGpgAgent
import com.mahdiwafy.keyvault.common.usecase.WindowCoroutineScope
import com.mahdiwafy.keyvault.feature.home.settings.LocalSettingPaneComponents
import com.mahdiwafy.keyvault.platform.Platform
import com.mahdiwafy.keyvault.res.*
import com.mahdiwafy.keyvault.res.Res
import com.mahdiwafy.keyvault.ui.icons.KeyVaultGpgKey
import kotlinx.coroutines.flow.combine
import org.jetbrains.compose.resources.stringResource
import org.koin.core.scope.Scope

fun settingGpgAgentProvider(
    koinScope: Scope,
) = settingGpgAgentProvider(
    getGpgAgent = koinScope.get(),
    getGpgAgentStatus = koinScope.get(),
    putGpgAgent = koinScope.get(),
    windowCoroutineScope = koinScope.get(),
)

fun settingGpgAgentProvider(
    getGpgAgent: GetGpgAgent,
    getGpgAgentStatus: GetGpgAgentStatus,
    putGpgAgent: PutGpgAgent,
    windowCoroutineScope: WindowCoroutineScope,
): SettingComponent = combine(
    getGpgAgent(),
    getGpgAgentStatus(),
) { gpgAgent, gpgAgentStatus ->
    val onCheckedChange = { shouldGpgAgent: Boolean ->
        putGpgAgent(shouldGpgAgent)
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
                "gpg",
                "gnupg",
                "git",
                "agent",
                "sign",
            ),
        ),
    ) {
        SettingGpgAgent(
            checked = gpgAgent,
            status = gpgAgentStatus,
            onCheckedChange = onCheckedChange,
        )
    }
}

@Composable
private fun SettingGpgAgent(
    checked: Boolean,
    status: AgentStatus,
    onCheckedChange: ((Boolean) -> Unit)?,
) {
    LocalSettingPaneComponents.current.KgSwitch(
        icon = Icons.Outlined.KeyVaultGpgKey,
        title = {
            Text(
                text = stringResource(Res.string.agent_title, stringResource(Res.string.protocol_gpg)),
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
