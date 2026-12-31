package com.mahdiwafy.keyvault.feature.home.settings.component

import androidx.compose.runtime.Composable
import com.mahdiwafy.keyvault.common.io.launchIn
import com.mahdiwafy.keyvault.common.usecase.GetDebugPremium
import com.mahdiwafy.keyvault.common.usecase.PutDebugPremium
import com.mahdiwafy.keyvault.common.usecase.WindowCoroutineScope
import com.mahdiwafy.keyvault.feature.home.settings.KgSwitch
import com.mahdiwafy.keyvault.feature.home.settings.LocalSettingPaneComponents
import com.mahdiwafy.keyvault.platform.util.isRelease
import kotlinx.coroutines.flow.map
import org.koin.core.scope.Scope

fun settingSubscriptionsDebug(
    koinScope: Scope,
) = settingSubscriptionsDebug(
    getDebugPremium = koinScope.get(),
    putDebugPremium = koinScope.get(),
    windowCoroutineScope = koinScope.get(),
)

fun settingSubscriptionsDebug(
    getDebugPremium: GetDebugPremium,
    putDebugPremium: PutDebugPremium,
    windowCoroutineScope: WindowCoroutineScope,
): SettingComponent = getDebugPremium().map { premium ->
    val onCheckedChange = { shouldBePremium: Boolean ->
        putDebugPremium(shouldBePremium)
            .launchIn(windowCoroutineScope)
        Unit
    }

    if (!isRelease) {
        SettingIi {
            SettingDebugPremium(
                checked = premium,
                onCheckedChange = onCheckedChange,
            )
        }
    } else {
        null
    }
}

@Composable
private fun SettingDebugPremium(
    checked: Boolean,
    onCheckedChange: ((Boolean) -> Unit)?,
) {
    LocalSettingPaneComponents.current.KgSwitch(
        title = "Force premium status",
        text = "Enables premium features in test builds.",
        checked = checked,
        onCheckedChange = onCheckedChange,
    )
}
