package com.mahdiwafy.keyvault.feature.home.settings.component

import com.mahdiwafy.keyvault.common.usecase.GetEnvironmentsApprovalWindowVariants
import com.mahdiwafy.keyvault.common.usecase.GetEnvironmentsMcpApprovalWindow
import com.mahdiwafy.keyvault.common.usecase.PutEnvironmentsMcpApprovalWindow
import com.mahdiwafy.keyvault.res.Res
import com.mahdiwafy.keyvault.res.pref_item_approval_window_title
import org.koin.core.scope.Scope

/** How long an MCP client, or a reader of a local `.env` file, keeps an approval. */
fun settingEnvironmentsMcpApprovalWindowProvider(
    koinScope: Scope,
): SettingComponent = environmentsSettingProvider {
    settingAgentApprovalWindowProvider(
        approvalWindow = koinScope.get<GetEnvironmentsMcpApprovalWindow>()(),
        approvalWindowVariants = koinScope.get<GetEnvironmentsApprovalWindowVariants>()(),
        putApprovalWindow = koinScope.get<PutEnvironmentsMcpApprovalWindow>(),
        windowCoroutineScope = koinScope.get(),
        context = koinScope.get(),
        platformClasses = environmentsPlatformClasses,
        searchTokens = listOf("environments", "mcp", "agent", "approval", "remember"),
        title = Res.string.pref_item_approval_window_title,
        actionIdPrefix = "settings.environmentsMcpApprovalWindow",
    )
}
