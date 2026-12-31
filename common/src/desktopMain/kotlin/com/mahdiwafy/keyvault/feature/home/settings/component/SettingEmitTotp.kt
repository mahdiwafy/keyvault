package com.mahdiwafy.keyvault.feature.home.settings.component

import kotlinx.coroutines.flow.flowOf
import org.koin.core.scope.Scope

actual fun settingEmitTotpProvider(
    koinScope: Scope,
): SettingComponent = flowOf(null)
