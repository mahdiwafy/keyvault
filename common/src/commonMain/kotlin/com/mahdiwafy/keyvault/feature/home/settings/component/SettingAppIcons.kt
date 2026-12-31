package com.mahdiwafy.keyvault.feature.home.settings.component

import androidx.compose.foundation.layout.RowScope
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Diamond
import androidx.compose.material3.LocalMinimumInteractiveComponentSize
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.unit.Dp
import arrow.core.partially1
import com.mahdiwafy.keyvault.common.io.launchIn
import com.mahdiwafy.keyvault.common.usecase.GetAppIcons
import com.mahdiwafy.keyvault.common.usecase.PutAppIcons
import com.mahdiwafy.keyvault.common.usecase.WindowCoroutineScope
import com.mahdiwafy.keyvault.feature.home.settings.KgSwitch
import com.mahdiwafy.keyvault.feature.home.settings.LocalSettingPaneComponents
import com.mahdiwafy.keyvault.feature.home.vault.component.FlatItemLayoutExpressive
import com.mahdiwafy.keyvault.res.*
import com.mahdiwafy.keyvault.res.Res
import com.mahdiwafy.keyvault.ui.FlatItemLayout
import com.mahdiwafy.keyvault.ui.FlatItemTextContent
import com.mahdiwafy.keyvault.ui.icons.Stub
import com.mahdiwafy.keyvault.ui.icons.icon
import kotlinx.coroutines.flow.map
import org.jetbrains.compose.resources.stringResource
import org.koin.core.scope.Scope

fun settingAppIconsProvider(
    koinScope: Scope,
) = settingAppIconsProvider(
    getAppIcons = koinScope.get(),
    putAppIcons = koinScope.get(),
    windowCoroutineScope = koinScope.get(),
)

fun settingAppIconsProvider(
    getAppIcons: GetAppIcons,
    putAppIcons: PutAppIcons,
    windowCoroutineScope: WindowCoroutineScope,
): SettingComponent = getAppIcons().map { appIcons ->
    val onCheckedChange = { shouldAppIcons: Boolean ->
        putAppIcons(shouldAppIcons)
            .launchIn(windowCoroutineScope)
        Unit
    }

    SettingIi(
        search = SettingIi.Search(
            group = "icon",
            tokens = listOf(
                "icon",
                "app",
            ),
        ),
    ) {
        SettingAppIcons(
            checked = appIcons,
            onCheckedChange = onCheckedChange,
        )
    }
}

@Composable
private fun SettingAppIcons(
    checked: Boolean,
    onCheckedChange: ((Boolean) -> Unit)?,
) {
    LocalSettingPaneComponents.current.KgSwitch(
        icon = Icons.Stub,
        title = stringResource(Res.string.pref_item_load_app_icons_title),
        checked = checked,
        onCheckedChange = onCheckedChange,
    )
}
