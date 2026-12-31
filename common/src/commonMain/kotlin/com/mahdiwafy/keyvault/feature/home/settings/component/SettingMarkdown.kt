package com.mahdiwafy.keyvault.feature.home.settings.component

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.TextFormat
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.mahdiwafy.keyvault.common.io.launchIn
import com.mahdiwafy.keyvault.common.usecase.GetMarkdown
import com.mahdiwafy.keyvault.common.usecase.PutMarkdown
import com.mahdiwafy.keyvault.common.usecase.WindowCoroutineScope
import com.mahdiwafy.keyvault.feature.home.settings.KgSwitch
import com.mahdiwafy.keyvault.feature.home.settings.LocalSettingPaneComponents
import com.mahdiwafy.keyvault.feature.navigation.LocalNavigationController
import com.mahdiwafy.keyvault.feature.navigation.NavigationIntent
import com.mahdiwafy.keyvault.platform.CurrentPlatform
import com.mahdiwafy.keyvault.platform.util.hasBrowser
import com.mahdiwafy.keyvault.res.*
import com.mahdiwafy.keyvault.res.Res
import kotlinx.coroutines.flow.map
import org.jetbrains.compose.resources.stringResource
import org.koin.core.scope.Scope

fun settingMarkdownProvider(
    koinScope: Scope,
) = settingMarkdownProvider(
    getMarkdown = koinScope.get(),
    putMarkdown = koinScope.get(),
    windowCoroutineScope = koinScope.get(),
)

fun settingMarkdownProvider(
    getMarkdown: GetMarkdown,
    putMarkdown: PutMarkdown,
    windowCoroutineScope: WindowCoroutineScope,
): SettingComponent = getMarkdown().map { markdown ->
    val onCheckedChange = { shouldMarkdown: Boolean ->
        putMarkdown(shouldMarkdown)
            .launchIn(windowCoroutineScope)
        Unit
    }

    SettingIi(
        search = SettingIi.Search(
            group = "ui",
            tokens = listOf(
                "markdown",
                "format",
                "note",
            ),
        ),
    ) {
        val navigationController by rememberUpdatedState(LocalNavigationController.current)
        val hasBrowser = CurrentPlatform
            .hasBrowser()
        SettingMarkdown(
            checked = markdown,
            onCheckedChange = onCheckedChange,
            onLearnMore = if (hasBrowser) {
                // lambda
                {
                    val intent = NavigationIntent.NavigateToBrowser(
                        url = "https://www.markdownguide.org/basic-syntax/",
                    )
                    navigationController.queue(intent)
                }
            } else {
                null
            },
        )
    }
}

@Composable
private fun SettingMarkdown(
    checked: Boolean,
    onCheckedChange: ((Boolean) -> Unit)?,
    onLearnMore: (() -> Unit)?,
) {
    LocalSettingPaneComponents.current.KgSwitch(
        icon = Icons.Outlined.TextFormat,
        title = stringResource(Res.string.pref_item_markdown_title),
        text = stringResource(Res.string.pref_item_markdown_text),
        footer = if (onLearnMore != null) {
            // composable
            {
                TextButton(
                    modifier = Modifier
                        .padding(
                            horizontal = getSettingsButtonStartPadding(),
                            vertical = 4.dp,
                        ),
                    onClick = {
                        onLearnMore()
                    },
                ) {
                    Text(
                        text = stringResource(Res.string.learn_more),
                    )
                }
            }
        } else {
            null
        },
        checked = checked,
        onCheckedChange = onCheckedChange,
    )
}
