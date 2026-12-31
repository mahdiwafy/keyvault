package com.mahdiwafy.keyvault.feature.home.settings.component

import com.mahdiwafy.keyvault.common.usecase.GetAgentApprovalTimeoutVariants
import com.mahdiwafy.keyvault.common.usecase.GetCliApprovalTimeout
import com.mahdiwafy.keyvault.common.usecase.PutCliApprovalTimeout
import org.koin.core.scope.Scope

/** How long a `keyvault` CLI approval prompt waits for the user. */
fun settingCliApprovalTimeoutProvider(
    koinScope: Scope,
): SettingComponent = cliSettingProvider {
    settingAgentApprovalTimeoutProvider(
        approvalTimeout = koinScope.get<GetCliApprovalTimeout>()(),
        approvalTimeoutVariants = koinScope.get<GetAgentApprovalTimeoutVariants>()(),
        putApprovalTimeout = koinScope.get<PutCliApprovalTimeout>(),
        windowCoroutineScope = koinScope.get(),
        context = koinScope.get(),
        platformClasses = cliPlatformClasses,
        searchTokens = listOf("cli", "run", "terminal", "approval", "timeout", "expire"),
        actionIdPrefix = "settings.cliApprovalTimeout",
    )
}
