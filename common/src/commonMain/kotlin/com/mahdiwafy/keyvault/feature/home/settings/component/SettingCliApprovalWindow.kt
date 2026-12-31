package com.mahdiwafy.keyvault.feature.home.settings.component

import com.mahdiwafy.keyvault.common.usecase.GetCliApprovalWindow
import com.mahdiwafy.keyvault.common.usecase.GetEnvironmentsApprovalWindowVariants
import com.mahdiwafy.keyvault.common.usecase.PutCliApprovalWindow
import com.mahdiwafy.keyvault.res.Res
import com.mahdiwafy.keyvault.res.pref_item_approval_window_title
import org.koin.core.scope.Scope

/** How long a terminal tab keeps an approval of the CLI. */
fun settingCliApprovalWindowProvider(
    koinScope: Scope,
): SettingComponent = cliSettingProvider {
    settingAgentApprovalWindowProvider(
        approvalWindow = koinScope.get<GetCliApprovalWindow>()(),
        approvalWindowVariants = koinScope.get<GetEnvironmentsApprovalWindowVariants>()(),
        putApprovalWindow = koinScope.get<PutCliApprovalWindow>(),
        windowCoroutineScope = koinScope.get(),
        context = koinScope.get(),
        platformClasses = cliPlatformClasses,
        searchTokens = listOf("cli", "run", "terminal", "approval", "remember"),
        title = Res.string.pref_item_approval_window_title,
        actionIdPrefix = "settings.cliApprovalWindow",
    )
}
