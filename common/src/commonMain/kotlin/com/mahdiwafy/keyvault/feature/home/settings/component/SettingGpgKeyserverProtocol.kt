package com.mahdiwafy.keyvault.feature.home.settings.component

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Dns
import com.mahdiwafy.keyvault.common.io.launchIn
import com.mahdiwafy.keyvault.common.model.GpgKeyserverConfig
import com.mahdiwafy.keyvault.common.usecase.GetGpgKeyserverConfig
import com.mahdiwafy.keyvault.common.usecase.PutGpgKeyserverConfig
import com.mahdiwafy.keyvault.common.usecase.WindowCoroutineScope
import com.mahdiwafy.keyvault.feature.home.settings.KgPicker
import com.mahdiwafy.keyvault.feature.home.settings.LocalSettingPaneComponents
import com.mahdiwafy.keyvault.feature.localization.TextHolder
import com.mahdiwafy.keyvault.platform.Platform
import com.mahdiwafy.keyvault.res.*
import com.mahdiwafy.keyvault.res.Res
import com.mahdiwafy.keyvault.ui.FlatItemAction
import kotlinx.coroutines.flow.map
import org.jetbrains.compose.resources.stringResource
import org.koin.core.scope.Scope

fun settingGpgKeyserverProtocolProvider(
    koinScope: Scope,
) = settingGpgKeyserverProtocolProvider(
    getGpgKeyserverConfig = koinScope.get(),
    putGpgKeyserverConfig = koinScope.get(),
    windowCoroutineScope = koinScope.get(),
)

fun settingGpgKeyserverProtocolProvider(
    getGpgKeyserverConfig: GetGpgKeyserverConfig,
    putGpgKeyserverConfig: PutGpgKeyserverConfig,
    windowCoroutineScope: WindowCoroutineScope,
): SettingComponent = getGpgKeyserverConfig()
    .map { config ->
        val dropdown = GpgKeyserverConfig.Protocol.entries
            .map { protocol ->
                FlatItemAction(
                    title = TextHolder.Value(protocol.name),
                    selected = protocol == config.protocol,
                    onClick = {
                        putGpgKeyserverConfig(config.copy(protocol = protocol))
                            .launchIn(windowCoroutineScope)
                    },
                )
            }

        SettingIi(
            platformClasses = listOf(
                Platform.Mobile.Android::class,
                Platform.Desktop.Linux::class,
                Platform.Desktop.MacOS::class,
                Platform.Desktop.Windows::class,
                Platform.Desktop.Other::class,
            ),
            search = SettingIi.Search(
                group = "security",
                tokens = listOf(
                    "gpg",
                    "keyserver",
                    "protocol",
                    "openpgp",
                    "hkp",
                    "vks",
                ),
            ),
        ) {
            LocalSettingPaneComponents.current.KgPicker(
                icon = Icons.Outlined.Dns,
                title = stringResource(Res.string.pref_item_gpg_keyserver_protocol_title),
                text = config.protocol.name,
                dropdown = dropdown,
            )
        }
    }
