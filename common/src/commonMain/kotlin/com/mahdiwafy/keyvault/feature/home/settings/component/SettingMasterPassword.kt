package com.mahdiwafy.keyvault.feature.home.settings.component

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Password
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import com.mahdiwafy.keyvault.feature.changepassword.ChangePasswordRouteFactory
import com.mahdiwafy.keyvault.feature.home.settings.KgAction
import com.mahdiwafy.keyvault.feature.home.settings.LocalSettingPaneComponents
import com.mahdiwafy.keyvault.feature.navigation.LocalNavigationController
import com.mahdiwafy.keyvault.feature.navigation.NavigationIntent
import com.mahdiwafy.keyvault.provider.nativeaccount.keys.NativeApprovalStoreManager
import com.mahdiwafy.keyvault.res.*
import com.mahdiwafy.keyvault.res.Res
import com.mahdiwafy.keyvault.ui.icons.ChevronIcon
import com.mahdiwafy.keyvault.ui.icons.icon
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import org.koin.core.scope.Scope

fun settingMasterPasswordProvider(
    koinScope: Scope,
) = settingMasterPasswordProvider(
    changePasswordRouteFactory = koinScope.get(),
    approvals = koinScope.getOrNull(),
)

fun settingMasterPasswordProvider(
    changePasswordRouteFactory: ChangePasswordRouteFactory,
    approvals: NativeApprovalStoreManager? = null,
): SettingComponent = kotlin.run {
    val summaries = approvals?.statuses()?.map { entries ->
        entries.any { it.pending } to entries.count { it.repair.isNotEmpty() }
    }?.onStart { emit(false to 0) }?.distinctUntilChanged() ?: flowOf(false to 0)
    summaries.map { (pending, count) ->
        SettingIi(
            search = SettingIi.Search(
                group = "password",
                tokens = listOf("app", "master", "password"),
            ),
        ) {
            val navigationController by rememberUpdatedState(LocalNavigationController.current)
            SettingMasterPassword(
                summary = when {
                    pending -> stringResource(Res.string.native_password_finishing)
                    count > 0 -> pluralStringResource(
                        Res.plurals.changepassword_native_accounts_need_attention_plural,
                        count,
                        count,
                        stringResource(Res.string.native_key_protection_title),
                    )
                    else -> null
                },
                onClick = {
                    navigationController.queue(NavigationIntent.NavigateToRoute(changePasswordRouteFactory.create()))
                },
            )
        }
    }
}

@Composable
private fun SettingMasterPassword(
    summary: String?,
    onClick: (() -> Unit)?,
) {
    LocalSettingPaneComponents.current.KgAction(
        icon = Icons.Outlined.Password,
        subIcon = Icons.Outlined.Refresh,
        title = stringResource(Res.string.pref_item_change_app_password_title),
        text = summary,
        trailing = {
            ChevronIcon()
        },
        onClick = onClick,
    )
}
