package com.mahdiwafy.keyvault.feature.home.settings.component

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.runtime.Composable
import com.mahdiwafy.keyvault.common.io.launchIn
import com.mahdiwafy.keyvault.common.usecase.GetGravatar
import com.mahdiwafy.keyvault.common.usecase.PutGravatar
import com.mahdiwafy.keyvault.common.usecase.WindowCoroutineScope
import com.mahdiwafy.keyvault.feature.home.settings.KgSwitch
import com.mahdiwafy.keyvault.feature.home.settings.LocalSettingPaneComponents
import com.mahdiwafy.keyvault.res.*
import com.mahdiwafy.keyvault.res.Res
import kotlinx.coroutines.flow.map
import org.jetbrains.compose.resources.stringResource
import org.koin.core.scope.Scope

fun settingGravatarProvider(
    koinScope: Scope,
) = settingGravatarProvider(
    getGravatar = koinScope.get(),
    putGravatar = koinScope.get(),
    windowCoroutineScope = koinScope.get(),
)

fun settingGravatarProvider(
    getGravatar: GetGravatar,
    putGravatar: PutGravatar,
    windowCoroutineScope: WindowCoroutineScope,
): SettingComponent = getGravatar().map { gravatar ->
    val onCheckedChange = { shouldBeEnabled: Boolean ->
        putGravatar(shouldBeEnabled)
            .launchIn(windowCoroutineScope)
        Unit
    }

    SettingIi(
        search = SettingIi.Search(
            group = "ui",
            tokens = listOf(
                "gravatar",
            ),
        ),
    ) {
        SettingGravatar(
            checked = gravatar,
            onCheckedChange = onCheckedChange,
        )
    }
}

@Composable
private fun SettingGravatar(
    checked: Boolean,
    onCheckedChange: ((Boolean) -> Unit)?,
) {
    LocalSettingPaneComponents.current.KgSwitch(
        icon = Icons.Outlined.AccountCircle,
        title = stringResource(Res.string.pref_item_load_gravatar_icons_title),
        checked = checked,
        onCheckedChange = onCheckedChange,
    )
}
