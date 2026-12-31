package com.mahdiwafy.keyvault.feature.home.settings.component

import com.mahdiwafy.keyvault.common.usecase.GetGpgAgentApprovalWindow
import com.mahdiwafy.keyvault.common.usecase.GetGpgAgentApprovalWindowVariants
import com.mahdiwafy.keyvault.common.usecase.PutGpgAgentApprovalWindow
import com.mahdiwafy.keyvault.common.usecase.WindowCoroutineScope
import com.mahdiwafy.keyvault.platform.LeContext
import com.mahdiwafy.keyvault.platform.Platform
import org.koin.core.scope.Scope

fun settingGpgAgentApprovalWindowProvider(
    koinScope: Scope,
) = settingGpgAgentApprovalWindowProvider(
    getGpgAgentApprovalWindow = koinScope.get(),
    getGpgAgentApprovalWindowVariants = koinScope.get(),
    putGpgAgentApprovalWindow = koinScope.get(),
    windowCoroutineScope = koinScope.get(),
    context = koinScope.get(),
)

fun settingGpgAgentApprovalWindowProvider(
    getGpgAgentApprovalWindow: GetGpgAgentApprovalWindow,
    getGpgAgentApprovalWindowVariants: GetGpgAgentApprovalWindowVariants,
    putGpgAgentApprovalWindow: PutGpgAgentApprovalWindow,
    windowCoroutineScope: WindowCoroutineScope,
    context: LeContext,
): SettingComponent = settingAgentApprovalWindowProvider(
    approvalWindow = getGpgAgentApprovalWindow(),
    approvalWindowVariants = getGpgAgentApprovalWindowVariants(),
    putApprovalWindow = putGpgAgentApprovalWindow,
    windowCoroutineScope = windowCoroutineScope,
    context = context,
    platformClasses = listOf(
        Platform.Mobile.Android::class,
        Platform.Desktop.Linux::class,
        Platform.Desktop.MacOS::class,
        Platform.Desktop.Windows::class,
        Platform.Desktop.Other::class,
    ),
    searchTokens = listOf(
        "gpg",
        "gnupg",
        "agent",
        "approval",
        "sign",
        "remember",
    ),
)
