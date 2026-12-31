package com.mahdiwafy.keyvault.feature.home.settings.component

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import com.mahdiwafy.keyvault.URL_GITHUB
import com.mahdiwafy.keyvault.common.usecase.GetAppBuildRef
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

fun settingAboutAppBuildRefProvider(
    koinScope: Scope,
) = settingAboutAppBuildRefProvider(
    getAppBuildRef = koinScope.get(),
)

fun settingAboutAppBuildRefProvider(
    getAppBuildRef: GetAppBuildRef,
): SettingComponent = getAppBuildRef()
    .map { buildRef ->
        if (buildRef.isBlank()) {
            return@map null
        }

        // composable
        SettingIi(
            search = SettingIi.Search(
                group = "about",
                tokens = listOf(
                    "about",
                    "app",
                    "build",
                    "ref",
                ),
            ),
        ) {
            SettingAboutAppBuildRef(
                buildRef = buildRef,
            )
        }
    }

@Composable
private fun SettingAboutAppBuildRef(
    buildRef: String,
) {
    val controller by rememberUpdatedState(LocalNavigationController.current)
    val hasBrowser = CurrentPlatform
        .hasBrowser()
    LocalSettingPaneComponents.current.KgAction(
        icon = null,
        title = stringResource(Res.string.pref_item_app_build_ref_title),
        text = buildRef,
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
                        "$URL_GITHUB/tree/$buildRef"
                    NavigationIntent.NavigateToBrowser(url)
                }
                controller.queue(intent)
            }
        } else {
            null
        },
    )
}
