package com.mahdiwafy.keyvault.feature.home.settings.component

import androidx.compose.foundation.layout.RowScope
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import com.mahdiwafy.keyvault.common.io.launchIn
import com.mahdiwafy.keyvault.common.usecase.GetVaultLockAfterTimeout
import com.mahdiwafy.keyvault.common.usecase.GetVaultLockAfterTimeoutVariants
import com.mahdiwafy.keyvault.common.usecase.PutVaultLockAfterTimeout
import com.mahdiwafy.keyvault.common.usecase.WindowCoroutineScope
import com.mahdiwafy.keyvault.feature.home.settings.KgPicker
import com.mahdiwafy.keyvault.feature.home.settings.KgSwitch
import com.mahdiwafy.keyvault.feature.home.settings.LocalSettingPaneComponents
import com.mahdiwafy.keyvault.feature.home.vault.component.FlatDropdownSimpleExpressive
import com.mahdiwafy.keyvault.feature.localization.TextHolder
import com.mahdiwafy.keyvault.feature.localization.textResource
import com.mahdiwafy.keyvault.platform.LeContext
import com.mahdiwafy.keyvault.res.*
import com.mahdiwafy.keyvault.res.Res
import com.mahdiwafy.keyvault.ui.FlatDropdown
import com.mahdiwafy.keyvault.ui.FlatItemAction
import com.mahdiwafy.keyvault.ui.FlatItemTextContent
import com.mahdiwafy.keyvault.ui.format
import com.mahdiwafy.keyvault.ui.icons.Stub
import com.mahdiwafy.keyvault.ui.icons.icon
import kotlin.time.Duration
import kotlinx.coroutines.flow.combine
import org.jetbrains.compose.resources.stringResource
import org.koin.core.scope.Scope

fun settingVaultLockAfterTimeoutProvider(
    koinScope: Scope,
) = settingVaultLockAfterTimeoutProvider(
    getVaultLockAfterTimeout = koinScope.get(),
    getVaultLockAfterTimeoutVariants = koinScope.get(),
    putVaultLockAfterTimeout = koinScope.get(),
    windowCoroutineScope = koinScope.get(),
    context = koinScope.get(),
)

fun settingVaultLockAfterTimeoutProvider(
    getVaultLockAfterTimeout: GetVaultLockAfterTimeout,
    getVaultLockAfterTimeoutVariants: GetVaultLockAfterTimeoutVariants,
    putVaultLockAfterTimeout: PutVaultLockAfterTimeout,
    windowCoroutineScope: WindowCoroutineScope,
    context: LeContext,
): SettingComponent = combine(
    getVaultLockAfterTimeout(),
    getVaultLockAfterTimeoutVariants(),
) { timeout, variants ->
    val text = getLockAfterDurationTitle(timeout, context)
    val dropdown = variants
        .map { duration ->
            val actionSelected = duration == timeout
            val actionTitle = getLockAfterDurationTitle(duration, context)
            FlatItemAction(
                id = "settings.vaultLockAfterTimeout.${duration.inWholeSeconds}",
                title = TextHolder.Value(actionTitle),
                selected = actionSelected,
                onClick = {
                    putVaultLockAfterTimeout(duration)
                        .launchIn(windowCoroutineScope)
                },
            )
        }

    SettingIi(
        search = SettingIi.Search(
            group = "lock",
            tokens = listOf(
                "vault",
                "lock",
                "timeout",
            ),
        ),
    ) {
        SettingLockAfterTimeout(
            text = text,
            dropdown = dropdown,
        )
    }
}

private suspend fun getLockAfterDurationTitle(duration: Duration, context: LeContext) = when (duration) {
    Duration.ZERO -> textResource(
        Res.string.pref_item_lock_vault_after_delay_immediately_text,
        context,
    )

    Duration.INFINITE -> textResource(
        Res.string.pref_item_lock_vault_after_delay_never_text,
        context,
    )

    else -> duration.format(context)
}

@Composable
fun SettingLockAfterTimeout(
    text: String,
    dropdown: List<FlatItemAction>,
) {
    LocalSettingPaneComponents.current.KgPicker(
        icon = Icons.Outlined.Timer,
        title = stringResource(Res.string.pref_item_lock_vault_after_delay_title),
        text = text,
        dropdown = dropdown,
    )
}
