package com.mahdiwafy.keyvault.feature.home.settings.component

import androidx.compose.material.icons.Icons
import androidx.compose.runtime.Composable
import com.mahdiwafy.keyvault.common.io.launchIn
import com.mahdiwafy.keyvault.common.usecase.GetCanWrite
import com.mahdiwafy.keyvault.common.usecase.GetWriteAccess
import com.mahdiwafy.keyvault.common.usecase.PutWriteAccess
import com.mahdiwafy.keyvault.common.usecase.WindowCoroutineScope
import com.mahdiwafy.keyvault.feature.home.settings.KgSwitch
import com.mahdiwafy.keyvault.feature.home.settings.LocalSettingPaneComponents
import com.mahdiwafy.keyvault.ui.icons.Stub
import kotlinx.coroutines.flow.combine
import org.koin.core.scope.Scope

fun settingWriteAccessProvider(
    koinScope: Scope,
) = settingWriteAccessProvider(
    getWriteAccess = koinScope.get(),
    putWriteAccess = koinScope.get(),
    getCanWrite = koinScope.get(),
    windowCoroutineScope = koinScope.get(),
)

fun settingWriteAccessProvider(
    getWriteAccess: GetWriteAccess,
    putWriteAccess: PutWriteAccess,
    getCanWrite: GetCanWrite,
    windowCoroutineScope: WindowCoroutineScope,
): SettingComponent = combine(
    getCanWrite(),
    getWriteAccess(),
) { canWrite, writeAccess ->
    val onCheckedChange = { shouldHaveWriteAccess: Boolean ->
        putWriteAccess(shouldHaveWriteAccess)
            .launchIn(windowCoroutineScope)
        Unit
    }

    SettingIi {
        SettingWriteAccess(
            checked = writeAccess,
            onCheckedChange = onCheckedChange.takeIf { canWrite },
        )
    }
}

@Composable
private fun SettingWriteAccess(
    checked: Boolean,
    onCheckedChange: ((Boolean) -> Unit)?,
) {
    LocalSettingPaneComponents.current.KgSwitch(
        icon = Icons.Stub,
        title = "Save edited changes",
        text = "May cause a partial data loss, be careful!",
        checked = checked,
        onCheckedChange = onCheckedChange,
    )
}
