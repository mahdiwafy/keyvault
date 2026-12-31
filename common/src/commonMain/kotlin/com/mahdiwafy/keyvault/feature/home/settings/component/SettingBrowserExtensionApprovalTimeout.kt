package com.mahdiwafy.keyvault.feature.home.settings.component

import com.mahdiwafy.keyvault.common.usecase.GetAgentApprovalTimeoutVariants
import com.mahdiwafy.keyvault.common.usecase.GetBrowserExtensionApprovalTimeout
import com.mahdiwafy.keyvault.common.usecase.PutBrowserExtensionApprovalTimeout
import org.koin.core.scope.Scope

/** How long a browser extension approval prompt waits for the user. */
fun settingBrowserExtensionApprovalTimeoutProvider(
    koinScope: Scope,
): SettingComponent = browserExtensionSettingProvider {
    settingAgentApprovalTimeoutProvider(
        approvalTimeout = koinScope.get<GetBrowserExtensionApprovalTimeout>()(),
        approvalTimeoutVariants = koinScope.get<GetAgentApprovalTimeoutVariants>()(),
        putApprovalTimeout = koinScope.get<PutBrowserExtensionApprovalTimeout>(),
        windowCoroutineScope = koinScope.get(),
        context = koinScope.get(),
        platformClasses = browserExtensionPlatformClasses,
        searchTokens = browserExtensionSearchTokens + listOf("approval", "timeout", "expire"),
        actionIdPrefix = "settings.browserExtensionApprovalTimeout",
    )
}
