package com.mahdiwafy.keyvault.feature.home.settings.component

import org.koin.core.scope.Scope

/** The status of KeyVault's fill keyboard, an Android input method. */
expect fun settingAutofillKeyboardProvider(
    koinScope: Scope,
): SettingComponent
