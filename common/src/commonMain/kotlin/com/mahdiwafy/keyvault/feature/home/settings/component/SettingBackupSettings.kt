package com.mahdiwafy.keyvault.feature.home.settings.component

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Backup
import androidx.compose.runtime.Composable
import com.mahdiwafy.keyvault.common.io.launchIn
import com.mahdiwafy.keyvault.common.usecase.BackupSettings
import com.mahdiwafy.keyvault.common.usecase.WindowCoroutineScope
import com.mahdiwafy.keyvault.feature.home.settings.KgAction
import com.mahdiwafy.keyvault.feature.home.settings.LocalSettingPaneComponents
import com.mahdiwafy.keyvault.platform.util.isRelease
import kotlinx.coroutines.flow.flow
import org.koin.core.scope.Scope

fun settingBackupSettings(
    koinScope: Scope,
) = settingBackupSettings(
    backupSettings = koinScope.get(),
    windowCoroutineScope = koinScope.get(),
)

fun settingBackupSettings(
    backupSettings: BackupSettings,
    windowCoroutineScope: WindowCoroutineScope,
): SettingComponent = flow {
    val onClick = {
        backupSettings()
            .launchIn(windowCoroutineScope)
        Unit
    }

    val state = if (!isRelease) {
        SettingIi {
            SettingBackupSettings(
                onClick = onClick,
            )
        }
    } else {
        null
    }
    emit(state)
}

@Composable
private fun SettingBackupSettings(
    onClick: (() -> Unit)?,
) {
    LocalSettingPaneComponents.current.KgAction(
        icon = Icons.Outlined.Backup,
        title = "Backup settings",
        onClick = onClick,
    )
}
