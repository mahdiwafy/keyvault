package com.mahdiwafy.keyvault.feature.home.settings.component

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BugReport
import androidx.compose.runtime.Composable
import com.mahdiwafy.keyvault.feature.home.settings.KgAction
import com.mahdiwafy.keyvault.feature.home.settings.LocalSettingPaneComponents
import com.mahdiwafy.keyvault.res.*
import com.mahdiwafy.keyvault.res.Res
import kotlinx.coroutines.flow.flowOf
import org.jetbrains.compose.resources.stringResource
import org.koin.core.scope.Scope

fun settingCrashProvider(
    koinScope: Scope,
): SettingComponent = run {
    val item = SettingIi {
        SettingCrash(
            onClick = {
                @Suppress("TooGenericExceptionThrown")
                throw RuntimeException("Test crash.")
            },
        )
    }
    flowOf(item)
}

@Composable
private fun SettingCrash(
    onClick: () -> Unit,
) {
    LocalSettingPaneComponents.current.KgAction(
        icon = Icons.Outlined.BugReport,
        title = stringResource(Res.string.pref_item_crash_title),
        onClick = onClick,
    )
}
