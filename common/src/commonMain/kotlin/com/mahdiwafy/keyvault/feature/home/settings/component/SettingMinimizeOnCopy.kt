package com.mahdiwafy.keyvault.feature.home.settings.component

import androidx.compose.runtime.Composable
import com.mahdiwafy.keyvault.common.io.launchIn
import com.mahdiwafy.keyvault.common.usecase.GetMinimizeOnCopy
import com.mahdiwafy.keyvault.common.usecase.PutMinimizeOnCopy
import com.mahdiwafy.keyvault.common.usecase.WindowCoroutineScope
import com.mahdiwafy.keyvault.feature.home.settings.KgSwitch
import com.mahdiwafy.keyvault.feature.home.settings.LocalSettingPaneComponents
import com.mahdiwafy.keyvault.platform.CurrentPlatform
import com.mahdiwafy.keyvault.platform.Platform
import com.mahdiwafy.keyvault.res.*
import com.mahdiwafy.keyvault.res.Res
import kotlinx.coroutines.flow.map
import org.jetbrains.compose.resources.stringResource
import org.koin.core.scope.Scope

fun settingMinimizeOnCopyProvider(
    koinScope: Scope,
) = settingMinimizeOnCopyProvider(
    getMinimizeOnCopy = koinScope.get(),
    putMinimizeOnCopy = koinScope.get(),
    windowCoroutineScope = koinScope.get(),
)

fun settingMinimizeOnCopyProvider(
    getMinimizeOnCopy: GetMinimizeOnCopy,
    putMinimizeOnCopy: PutMinimizeOnCopy,
    windowCoroutineScope: WindowCoroutineScope,
): SettingComponent = getMinimizeOnCopy().map { minimizeOnCopy ->
    val onCheckedChange = { shouldMinimizeOnCopy: Boolean ->
        putMinimizeOnCopy(shouldMinimizeOnCopy)
            .launchIn(windowCoroutineScope)
        Unit
    }

    if (CurrentPlatform is Platform.Desktop) {
        SettingIi(
            search = SettingIi.Search(
                group = "ux",
                tokens = listOf(
                    "minimize",
                    "copy",
                    "clipboard",
                ),
            ),
        ) {
            SettingMinimizeOnCopy(
                checked = minimizeOnCopy,
                onCheckedChange = onCheckedChange,
            )
        }
    } else {
        null
    }
}

@Composable
private fun SettingMinimizeOnCopy(
    checked: Boolean,
    onCheckedChange: ((Boolean) -> Unit)?,
) {
    LocalSettingPaneComponents.current.KgSwitch(
        title = stringResource(Res.string.pref_item_minimize_on_copy_title),
        checked = checked,
        onCheckedChange = onCheckedChange,
    )
}
