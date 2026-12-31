package com.mahdiwafy.keyvault.feature.home.settings.component

import com.mahdiwafy.keyvault.common.usecase.GetBrowserExtensionApprovalWindow
import com.mahdiwafy.keyvault.common.usecase.GetEnvironmentsApprovalWindowVariants
import com.mahdiwafy.keyvault.common.usecase.PutBrowserExtensionApprovalWindow
import com.mahdiwafy.keyvault.res.Res
import com.mahdiwafy.keyvault.res.pref_item_approval_window_title
import org.koin.core.scope.Scope

/** How long a paired browser keeps an approval to fill an item on a site. */
fun settingBrowserExtensionApprovalWindowProvider(
    koinScope: Scope,
): SettingComponent = browserExtensionSettingProvider {
    settingAgentApprovalWindowProvider(
        approvalWindow = koinScope.get<GetBrowserExtensionApprovalWindow>()(),
        approvalWindowVariants = koinScope.get<GetEnvironmentsApprovalWindowVariants>()(),
        putApprovalWindow = koinScope.get<PutBrowserExtensionApprovalWindow>(),
        windowCoroutineScope = koinScope.get(),
        context = koinScope.get(),
        platformClasses = browserExtensionPlatformClasses,
        searchTokens = browserExtensionSearchTokens + listOf("approval", "remember"),
        title = Res.string.pref_item_approval_window_title,
        actionIdPrefix = "settings.browserExtensionApprovalWindow",
    )
}
