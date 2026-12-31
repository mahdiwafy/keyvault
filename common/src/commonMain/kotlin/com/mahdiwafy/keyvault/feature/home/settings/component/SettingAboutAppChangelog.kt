package com.mahdiwafy.keyvault.feature.home.settings.component

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import com.mahdiwafy.keyvault.URL_GITHUB
import com.mahdiwafy.keyvault.common.usecase.GetVersionLog
import com.mahdiwafy.keyvault.feature.home.settings.KgAction
import com.mahdiwafy.keyvault.feature.home.settings.LocalSettingPaneComponents
import com.mahdiwafy.keyvault.feature.navigation.LocalNavigationController
import com.mahdiwafy.keyvault.feature.navigation.NavigationIntent
import com.mahdiwafy.keyvault.platform.CurrentPlatform
import com.mahdiwafy.keyvault.platform.util.hasBrowser
import com.mahdiwafy.keyvault.res.*
import com.mahdiwafy.keyvault.res.Res
import com.mahdiwafy.keyvault.ui.icons.ChevronIcon
import kotlinx.coroutines.flow.map
import org.jetbrains.compose.resources.stringResource
import org.koin.core.scope.Scope

fun settingAboutAppChangelogProvider(
    koinScope: Scope,
) = settingAboutAppChangelogProvider(
    getVersionLog = koinScope.get(),
)

fun settingAboutAppChangelogProvider(
    getVersionLog: GetVersionLog,
): SettingComponent = getVersionLog()
    .map { log ->
        if (log.size < 2) {
            return@map null
        }

        val newRef = log[0].ref
        val oldRef = log[1].ref

        // composable
        SettingIi(
            search = SettingIi.Search(
                group = "about",
                tokens = listOf(
                    "about",
                    "app",
                    "changelog",
                ),
            ),
        ) {
            SettingAboutAppChangelog(
                newRef = newRef,
                oldRef = oldRef,
            )
        }
    }

@Composable
private fun SettingAboutAppChangelog(
    newRef: String,
    oldRef: String,
) {
    val controller by rememberUpdatedState(LocalNavigationController.current)
    val hasBrowser = CurrentPlatform
        .hasBrowser()
    LocalSettingPaneComponents.current.KgAction(
        icon = null,
        title = stringResource(Res.string.pref_item_app_changelog_title),
        text = "$newRef...$oldRef",
        trailing = if (hasBrowser) {
            // composable
            {
                ChevronIcon()
            }
        } else {
            null
        },
        onClick = if (hasBrowser) {
            // lambda
            {
                val intent = run {
                    val url =
                        "$URL_GITHUB/compare/$oldRef...$newRef"
                    NavigationIntent.NavigateToBrowser(url)
                }
                controller.queue(intent)
            }
        } else {
            null
        },
    )
}
