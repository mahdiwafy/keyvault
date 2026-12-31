package com.mahdiwafy.keyvault.feature.home.settings.component

import android.app.Application
import android.content.Context
import androidx.compose.material.icons.Icons
import androidx.compose.runtime.Composable
import arrow.core.getOrElse
import com.mahdiwafy.keyvault.android.clipboard.KeyVaultClipboardService
import com.mahdiwafy.keyvault.common.model.TotpToken
import com.mahdiwafy.keyvault.feature.home.settings.KgAction
import com.mahdiwafy.keyvault.feature.home.settings.LocalSettingPaneComponents
import com.mahdiwafy.keyvault.ui.icons.KeyVaultTwoFa
import kotlinx.coroutines.flow.flowOf
import org.koin.core.scope.Scope

actual fun settingEmitTotpProvider(
    koinScope: Scope,
): SettingComponent = settingEmitTotpProvider(
    context = koinScope.get<Application>(),
)

fun settingEmitTotpProvider(
    context: Context,
): SettingComponent = kotlin.run {
    val totp = TotpToken.parse("keyvault")
        .getOrElse { e ->
            throw e
        }

    val item = SettingIi {
        SettingEmitTotp(
            onClick = {
                val intent = KeyVaultClipboardService.getIntent(
                    context = context,
                    cipherName = "Test cipher",
                    totpToken = totp,
                    autoCopy = false,
                )
                context.startForegroundService(intent)
            },
        )
    }
    flowOf(item)
}

@Composable
fun SettingEmitTotp(
    onClick: () -> Unit,
) {
    LocalSettingPaneComponents.current.KgAction(
        icon = Icons.Outlined.KeyVaultTwoFa,
        title = "Emit TOTP",
        onClick = onClick,
    )
}
