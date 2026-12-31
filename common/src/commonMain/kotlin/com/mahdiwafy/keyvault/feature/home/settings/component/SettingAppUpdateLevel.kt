package com.mahdiwafy.keyvault.feature.home.settings.component

import com.mahdiwafy.keyvault.common.io.launchIn
import com.mahdiwafy.keyvault.common.model.AppUpdateLevel
import com.mahdiwafy.keyvault.common.usecase.GetAppUpdateLevel
import com.mahdiwafy.keyvault.common.usecase.PutAppUpdateLevel
import com.mahdiwafy.keyvault.common.usecase.WindowCoroutineScope
import com.mahdiwafy.keyvault.feature.home.settings.KgPicker
import com.mahdiwafy.keyvault.feature.home.settings.LocalSettingPaneComponents
import com.mahdiwafy.keyvault.feature.localization.TextHolder
import com.mahdiwafy.keyvault.res.Res
import com.mahdiwafy.keyvault.res.*
import com.mahdiwafy.keyvault.ui.FlatItemAction
import kotlinx.coroutines.flow.map
import org.jetbrains.compose.resources.stringResource
import org.koin.core.scope.Scope

fun settingAppUpdateLevelProvider(
    koinScope: Scope,
) = settingAppUpdateLevelProvider(
    getAppUpdateLevel = koinScope.get(),
    putAppUpdateLevel = koinScope.get(),
    windowCoroutineScope = koinScope.get(),
)

fun settingAppUpdateLevelProvider(
    getAppUpdateLevel: GetAppUpdateLevel,
    putAppUpdateLevel: PutAppUpdateLevel,
    windowCoroutineScope: WindowCoroutineScope,
): SettingComponent = getAppUpdateLevel().map { level ->
    val dropdown = AppUpdateLevel.entries.map { entry ->
        FlatItemAction(
            id = "settings.appUpdateLevel.${entry.key}",
            title = TextHolder.Res(entry.title),
            selected = entry == level,
            onClick = {
                putAppUpdateLevel(entry)
                    .launchIn(windowCoroutineScope)
            },
        )
    }

    SettingIi(
        search = SettingIi.Search(
            group = "about",
            tokens = listOf("app", "update", "release", "version", "new", "notify", "notification"),
        ),
    ) {
        LocalSettingPaneComponents.current.KgPicker(
            title = stringResource(Res.string.pref_item_app_update_level_title),
            text = stringResource(level.title),
            dropdown = dropdown,
        )
    }
}
