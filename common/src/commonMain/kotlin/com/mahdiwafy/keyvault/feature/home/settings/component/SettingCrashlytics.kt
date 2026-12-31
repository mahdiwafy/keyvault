package com.mahdiwafy.keyvault.feature.home.settings.component

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BugReport
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import com.mahdiwafy.keyvault.feature.home.settings.KgSwitch
import com.mahdiwafy.keyvault.feature.home.settings.LocalSettingPaneComponents
import com.mahdiwafy.keyvault.platform.crashlyticsIsEnabledFlow
import com.mahdiwafy.keyvault.platform.crashlyticsSetEnabled
import com.mahdiwafy.keyvault.res.*
import com.mahdiwafy.keyvault.res.Res
import kotlinx.coroutines.flow.map
import org.jetbrains.compose.resources.stringResource
import org.koin.core.scope.Scope

fun settingCrashlyticsProvider(
    koinScope: Scope,
): SettingComponent = run {
    crashlyticsIsEnabledFlow()
        .map { checked ->
            val onCheckedChange = { shouldCheck: Boolean ->
                crashlyticsSetEnabled(shouldCheck)
            }

            SettingIi(
                search = SettingIi.Search(
                    group = "analytics",
                    tokens = listOf(
                        "crash",
                        "report",
                        "analytics",
                    ),
                ),
            ) {
                SettingCrashlytics(
                    checked = checked,
                    onCheckedChange = onCheckedChange,
                )
            }
        }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SettingCrashlytics(
    checked: Boolean?,
    onCheckedChange: ((Boolean) -> Unit)?,
) {
    LocalSettingPaneComponents.current.KgSwitch(
        icon = Icons.Outlined.BugReport,
        title = stringResource(Res.string.pref_item_send_crash_reports_title),
        checked = checked == true,
        onCheckedChange = onCheckedChange,
    )
}
