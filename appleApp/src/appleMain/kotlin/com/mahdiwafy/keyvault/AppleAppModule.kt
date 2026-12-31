package com.mahdiwafy.keyvault

import com.mahdiwafy.keyvault.core.session.usecase.PlatformVaultModule
import com.mahdiwafy.keyvault.di.GlobalModuleCommon
import com.mahdiwafy.keyvault.di.VaultModuleCommon
import com.mahdiwafy.keyvault.feature.navigation.NavigationModule
import org.koin.core.module.Module

internal expect fun applePlatformModule(): Module

/** The complete application graph of the native Apple apps, in load order. */
internal fun appleKoinModules(): List<Module> = listOf(
    GlobalModuleCommon().module,
    VaultModuleCommon().module,
    PlatformVaultModule().module,
    applePlatformModule(),
    AppleKeyVaultSyncModule().module,
    NavigationModule().module,
)
