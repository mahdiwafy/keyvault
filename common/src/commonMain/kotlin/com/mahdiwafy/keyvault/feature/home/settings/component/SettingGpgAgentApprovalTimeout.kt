package com.mahdiwafy.keyvault.feature.home.settings.component

import com.mahdiwafy.keyvault.common.usecase.GetAgentApprovalTimeoutVariants
import com.mahdiwafy.keyvault.common.usecase.GetGpgAgentApprovalTimeout
import com.mahdiwafy.keyvault.common.usecase.PutGpgAgentApprovalTimeout
import org.koin.core.scope.Scope

/** How long a GPG agent approval prompt waits for the user. */
fun settingGpgAgentApprovalTimeoutProvider(
    koinScope: Scope,
): SettingComponent = platformSettingProvider(agentApprovalTimeoutPlatformClasses) {
    settingAgentApprovalTimeoutProvider(
        approvalTimeout = koinScope.get<GetGpgAgentApprovalTimeout>()(),
        approvalTimeoutVariants = koinScope.get<GetAgentApprovalTimeoutVariants>()(),
        putApprovalTimeout = koinScope.get<PutGpgAgentApprovalTimeout>(),
        windowCoroutineScope = koinScope.get(),
        context = koinScope.get(),
        platformClasses = agentApprovalTimeoutPlatformClasses,
        searchTokens = listOf("gpg", "gnupg", "agent", "approval", "sign", "timeout", "expire"),
        actionIdPrefix = "settings.gpgAgentApprovalTimeout",
    )
}
