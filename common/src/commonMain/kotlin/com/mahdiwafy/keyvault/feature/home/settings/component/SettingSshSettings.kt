package com.mahdiwafy.keyvault.feature.home.settings.component

import androidx.compose.material.icons.Icons
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import com.mahdiwafy.keyvault.common.usecase.WindowCoroutineScope
import com.mahdiwafy.keyvault.feature.home.settings.LocalSettingPaneComponents
import com.mahdiwafy.keyvault.feature.home.settings.ssh.SshSettingsRoute
import com.mahdiwafy.keyvault.feature.navigation.LocalNavigationController
import com.mahdiwafy.keyvault.feature.navigation.NavigationIntent
import com.mahdiwafy.keyvault.platform.CurrentPlatform
import com.mahdiwafy.keyvault.platform.Platform
import com.mahdiwafy.keyvault.platform.util.hasWatch
import com.mahdiwafy.keyvault.res.*
import com.mahdiwafy.keyvault.res.Res
import com.mahdiwafy.keyvault.ui.icons.ChevronIcon
import com.mahdiwafy.keyvault.ui.icons.KeyVaultSshKey
import kotlinx.coroutines.flow.flow
import org.jetbrains.compose.resources.stringResource
import org.koin.core.scope.Scope

fun settingSshSettingsProvider(
    koinScope: Scope,
) = settingSshSettingsProvider(
    windowCoroutineScope = koinScope.get(),
)

fun settingSshSettingsProvider(
    windowCoroutineScope: WindowCoroutineScope,
): SettingComponent = flow {
    // I can not imagine many people running the
    // SSH agent on their watch.
    if (CurrentPlatform.hasWatch()) {
        emit(null)
        return@flow
    }

    val item = SettingIi(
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
        val navigationController by rememberUpdatedState(LocalNavigationController.current)
        SettingSshSettings(
            onClick = {
                val intent = NavigationIntent.NavigateToRoute(SshSettingsRoute)
                navigationController.queue(intent)
            },
        )
    }
    emit(item)
}

@Composable
private fun SettingSshSettings(
    onClick: (() -> Unit)?,
) {
    LocalSettingPaneComponents.current.KgAction(
        icon = Icons.Outlined.KeyVaultSshKey,
        title = {
            Text(
                text = stringResource(Res.string.agent_title, stringResource(Res.string.protocol_ssh)),
            )
        },
        trailing = {
            ChevronIcon()
        },
        onClick = onClick,
    )
}
