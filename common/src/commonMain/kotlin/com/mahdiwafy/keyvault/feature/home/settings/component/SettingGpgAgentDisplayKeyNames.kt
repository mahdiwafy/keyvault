package com.mahdiwafy.keyvault.feature.home.settings.component

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Key
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.mahdiwafy.keyvault.common.io.launchIn
import com.mahdiwafy.keyvault.common.usecase.GetGpgAgentDisplayKeyNames
import com.mahdiwafy.keyvault.common.usecase.PutGpgAgentDisplayKeyNames
import com.mahdiwafy.keyvault.common.usecase.WindowCoroutineScope
import com.mahdiwafy.keyvault.feature.home.settings.LocalSettingPaneComponents
import com.mahdiwafy.keyvault.platform.Platform
import com.mahdiwafy.keyvault.res.*
import com.mahdiwafy.keyvault.res.Res
import com.mahdiwafy.keyvault.ui.MediumEmphasisAlpha
import com.mahdiwafy.keyvault.ui.theme.combineAlpha
import kotlinx.coroutines.flow.map
import org.jetbrains.compose.resources.stringResource
import org.koin.core.scope.Scope

fun settingGpgAgentDisplayKeyNamesProvider(
    koinScope: Scope,
) = settingGpgAgentDisplayKeyNamesProvider(
    getGpgAgentDisplayKeyNames = koinScope.get(),
    putGpgAgentDisplayKeyNames = koinScope.get(),
    windowCoroutineScope = koinScope.get(),
)

fun settingGpgAgentDisplayKeyNamesProvider(
    getGpgAgentDisplayKeyNames: GetGpgAgentDisplayKeyNames,
    putGpgAgentDisplayKeyNames: PutGpgAgentDisplayKeyNames,
    windowCoroutineScope: WindowCoroutineScope,
): SettingComponent = getGpgAgentDisplayKeyNames().map { displayKeyNames ->
    val onCheckedChange = { shouldDisplayKeyNames: Boolean ->
        putGpgAgentDisplayKeyNames(shouldDisplayKeyNames)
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
                "agent",
                "key",
                "name",
                "display",
            ),
        ),
    ) {
        SettingGpgAgentDisplayKeyNames(
            checked = displayKeyNames,
            onCheckedChange = onCheckedChange,
        )
    }
}

@Composable
private fun SettingGpgAgentDisplayKeyNames(
    checked: Boolean,
    onCheckedChange: ((Boolean) -> Unit)?,
) {
    LocalSettingPaneComponents.current.KgSwitch(
        icon = Icons.Outlined.Key,
        title = {
            Text(
                text = stringResource(Res.string.pref_item_agent_display_key_names_title),
            )
        },
        text = {
            Column {
                Spacer(
                    modifier = Modifier
                        .height(8.dp),
                )
                Text(
                    color = LocalContentColor.current
                        .combineAlpha(MediumEmphasisAlpha),
                    style = MaterialTheme.typography.bodySmall,
                    text = stringResource(Res.string.pref_item_agent_display_key_names_note),
                )
            }
        },
        checked = checked,
        onCheckedChange = onCheckedChange,
    )
}
