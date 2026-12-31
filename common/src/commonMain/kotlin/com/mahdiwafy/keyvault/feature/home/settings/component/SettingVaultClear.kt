package com.mahdiwafy.keyvault.feature.home.settings.component

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DeleteForever
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.runtime.Composable
import com.mahdiwafy.keyvault.common.io.launchIn
import com.mahdiwafy.keyvault.common.usecase.ClearData
import com.mahdiwafy.keyvault.common.usecase.WindowCoroutineScope
import com.mahdiwafy.keyvault.feature.home.settings.KgAction
import com.mahdiwafy.keyvault.feature.home.settings.LocalSettingPaneComponents
import com.mahdiwafy.keyvault.platform.CurrentPlatform
import com.mahdiwafy.keyvault.platform.util.hasWatch
import com.mahdiwafy.keyvault.res.*
import com.mahdiwafy.keyvault.res.Res
import kotlinx.coroutines.flow.flowOf
import org.jetbrains.compose.resources.stringResource
import org.koin.core.scope.Scope

fun settingVaultClearProvider(
    koinScope: Scope,
) = settingVaultClearProvider(
    clearData = koinScope.get(),
    windowCoroutineScope = koinScope.get(),
)

fun settingVaultClearProvider(
    clearData: ClearData,
    windowCoroutineScope: WindowCoroutineScope,
): SettingComponent = run {
    if (!CurrentPlatform.hasWatch()) {
        return@run flowOf(null)
    }

    val item = SettingIi(
        search = SettingIi.Search(
            group = "clear",
            tokens = listOf(
                "vault",
                "clear",
            ),
        ),
    ) {
        SettingVaultClear(
            onClick = {
                clearData()
                    .launchIn(windowCoroutineScope)
            },
        )
    }
    flowOf(item)
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun SettingVaultClear(
    onClick: () -> Unit,
) {
    LocalSettingPaneComponents.current.KgAction(
        icon = Icons.Outlined.DeleteForever,
        title = stringResource(Res.string.pref_item_clear_vault_title),
        onClick = onClick,
    )
}
