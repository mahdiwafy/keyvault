package com.mahdiwafy.keyvault.feature.home.settings.component

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Timer
import com.mahdiwafy.keyvault.common.io.launchIn
import com.mahdiwafy.keyvault.common.usecase.GetGpgKeyserverRefreshInterval
import com.mahdiwafy.keyvault.common.usecase.GetGpgKeyserverRefreshIntervalVariants
import com.mahdiwafy.keyvault.common.usecase.PutGpgKeyserverRefreshInterval
import com.mahdiwafy.keyvault.common.usecase.WindowCoroutineScope
import com.mahdiwafy.keyvault.feature.home.settings.KgPicker
import com.mahdiwafy.keyvault.feature.home.settings.LocalSettingPaneComponents
import com.mahdiwafy.keyvault.feature.localization.TextHolder
import com.mahdiwafy.keyvault.platform.LeContext
import com.mahdiwafy.keyvault.platform.Platform
import com.mahdiwafy.keyvault.res.*
import com.mahdiwafy.keyvault.res.Res
import com.mahdiwafy.keyvault.ui.FlatItemAction
import com.mahdiwafy.keyvault.ui.format
import kotlinx.coroutines.flow.combine
import org.jetbrains.compose.resources.stringResource
import org.koin.core.scope.Scope

fun settingGpgKeyserverRefreshIntervalProvider(
    koinScope: Scope,
) = settingGpgKeyserverRefreshIntervalProvider(
    getGpgKeyserverRefreshInterval = koinScope.get(),
    getGpgKeyserverRefreshIntervalVariants = koinScope.get(),
    putGpgKeyserverRefreshInterval = koinScope.get(),
    windowCoroutineScope = koinScope.get(),
    context = koinScope.get(),
)

fun settingGpgKeyserverRefreshIntervalProvider(
    getGpgKeyserverRefreshInterval: GetGpgKeyserverRefreshInterval,
    getGpgKeyserverRefreshIntervalVariants: GetGpgKeyserverRefreshIntervalVariants,
    putGpgKeyserverRefreshInterval: PutGpgKeyserverRefreshInterval,
    windowCoroutineScope: WindowCoroutineScope,
    context: LeContext,
): SettingComponent = combine(
    getGpgKeyserverRefreshInterval(),
    getGpgKeyserverRefreshIntervalVariants(),
) { interval, variants ->
    val text = interval.format(context)
    val dropdown = variants
        .map { duration ->
            val actionTitle = duration.format(context)
            FlatItemAction(
                title = TextHolder.Value(actionTitle),
                selected = duration == interval,
                onClick = {
                    putGpgKeyserverRefreshInterval(duration)
                        .launchIn(windowCoroutineScope)
                },
            )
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
                "keyserver",
                "refresh",
                "interval",
                "openpgp",
            ),
        ),
    ) {
        LocalSettingPaneComponents.current.KgPicker(
            icon = Icons.Outlined.Timer,
            title = stringResource(Res.string.pref_item_gpg_keyserver_refresh_interval_title),
            text = text,
            dropdown = dropdown,
        )
    }
}
