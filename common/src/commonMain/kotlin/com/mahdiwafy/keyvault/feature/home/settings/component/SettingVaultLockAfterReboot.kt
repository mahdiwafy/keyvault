package com.mahdiwafy.keyvault.feature.home.settings.component

import androidx.compose.material.icons.Icons
import androidx.compose.runtime.Composable
import com.mahdiwafy.keyvault.common.io.launchIn
import com.mahdiwafy.keyvault.common.usecase.GetVaultLockAfterReboot
import com.mahdiwafy.keyvault.common.usecase.GetVaultPersist
import com.mahdiwafy.keyvault.common.usecase.PutVaultLockAfterReboot
import com.mahdiwafy.keyvault.common.usecase.WindowCoroutineScope
import com.mahdiwafy.keyvault.feature.home.settings.KgSwitch
import com.mahdiwafy.keyvault.feature.home.settings.LocalSettingPaneComponents
import com.mahdiwafy.keyvault.res.*
import com.mahdiwafy.keyvault.res.Res
import com.mahdiwafy.keyvault.ui.ExpandedIfNotEmpty
import com.mahdiwafy.keyvault.ui.icons.Stub
import kotlinx.coroutines.flow.combine
import org.jetbrains.compose.resources.stringResource
import org.koin.core.scope.Scope

fun settingVaultLockAfterRebootProvider(
    koinScope: Scope,
) = settingVaultLockAfterRebootProvider(
    getVaultPersist = koinScope.get(),
    getVaultLockAfterReboot = koinScope.get(),
    putVaultLockAfterReboot = koinScope.get(),
    windowCoroutineScope = koinScope.get(),
)

fun settingVaultLockAfterRebootProvider(
    getVaultPersist: GetVaultPersist,
    getVaultLockAfterReboot: GetVaultLockAfterReboot,
    putVaultLockAfterReboot: PutVaultLockAfterReboot,
    windowCoroutineScope: WindowCoroutineScope,
): SettingComponent = combine(
    getVaultPersist(),
    getVaultLockAfterReboot(),
) { persist, lockAfterReboot ->
    val onCheckedChange = { shouldLockAfterReboot: Boolean ->
        putVaultLockAfterReboot(shouldLockAfterReboot)
            .launchIn(windowCoroutineScope)
        Unit
    }

    SettingIi(
        search = SettingIi.Search(
            group = "lock",
            tokens = listOf(
                "vault",
                "lock",
                "reboot",
            ),
        ),
    ) {
        // If the vault is not stored on a disk then it by
        // definition cannot survive a reboot.
        ExpandedIfNotEmpty(
            valueOrNull = Unit.takeIf { persist },
        ) {
            SettingLockAfterReboot(
                checked = lockAfterReboot,
                onCheckedChange = null,
            )
        }
    }
}

@Composable
private fun SettingLockAfterReboot(
    checked: Boolean,
    onCheckedChange: ((Boolean) -> Unit)?,
) {
    LocalSettingPaneComponents.current.KgSwitch(
        icon = Icons.Stub,
        title = stringResource(Res.string.pref_item_lock_vault_after_reboot_title),
        text = stringResource(Res.string.pref_item_lock_vault_after_reboot_text),
        checked = checked,
        onCheckedChange = onCheckedChange,
    )
}
