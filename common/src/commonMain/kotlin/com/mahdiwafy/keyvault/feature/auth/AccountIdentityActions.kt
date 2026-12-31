package com.mahdiwafy.keyvault.feature.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ColorLens
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.mahdiwafy.keyvault.common.io.launchIn
import com.mahdiwafy.keyvault.common.model.AccentColors
import com.mahdiwafy.keyvault.common.model.AccountId
import com.mahdiwafy.keyvault.common.model.DAccount
import com.mahdiwafy.keyvault.common.model.DProfile
import com.mahdiwafy.keyvault.common.usecase.CopyText
import com.mahdiwafy.keyvault.common.usecase.PutAccountColorById
import com.mahdiwafy.keyvault.common.usecase.PutAccountNameById
import com.mahdiwafy.keyvault.feature.colorpicker.ColorPickerRoute
import com.mahdiwafy.keyvault.feature.colorpicker.createColorPickerDialogIntent
import com.mahdiwafy.keyvault.feature.confirmation.ConfirmationRoute
import com.mahdiwafy.keyvault.feature.confirmation.ConfirmationRouteFactory
import com.mahdiwafy.keyvault.feature.confirmation.createConfirmationDialogIntent
import com.mahdiwafy.keyvault.feature.home.vault.model.VaultViewItem
import com.mahdiwafy.keyvault.feature.largetype.LargeTypeRoute
import com.mahdiwafy.keyvault.feature.localization.wrap
import com.mahdiwafy.keyvault.feature.navigation.NavigationIntent
import com.mahdiwafy.keyvault.feature.navigation.state.RememberStateFlowScope
import com.mahdiwafy.keyvault.feature.navigation.state.onClick
import com.mahdiwafy.keyvault.res.Res
import com.mahdiwafy.keyvault.res.account_action_change_color_title
import com.mahdiwafy.keyvault.res.account_action_change_name_title
import com.mahdiwafy.keyvault.res.account_name
import com.mahdiwafy.keyvault.res.copy
import com.mahdiwafy.keyvault.ui.FlatItemAction
import com.mahdiwafy.keyvault.ui.buildContextItems
import com.mahdiwafy.keyvault.ui.icons.icon
import com.mahdiwafy.keyvault.ui.icons.iconSmall
import com.mahdiwafy.keyvault.ui.theme.isDark
import com.mahdiwafy.keyvault.ui.theme.toColor

internal fun RememberStateFlowScope.openWebVaultAction(account: DAccount?): (() -> Unit)? {
    val url = account?.webVaultUrl ?: return null
    return { navigate(NavigationIntent.NavigateToBrowser(url)) }
}

internal fun accountEditActions(
    scope: RememberStateFlowScope,
    profile: DProfile,
    confirmationRouteFactory: ConfirmationRouteFactory,
    putAccountNameById: PutAccountNameById,
    putAccountColorById: PutAccountColorById,
): List<FlatItemAction> {
    val accountId = AccountId(profile.accountId)
    val changeName = FlatItemAction(
        id = "account.name.edit",
        icon = Icons.Outlined.Edit,
        title = Res.string.account_action_change_name_title.wrap(),
        onClick = scope.onClick {
            val intent = scope.createConfirmationDialogIntent(
                confirmationRouteFactory = confirmationRouteFactory,
                icon = icon(Icons.Outlined.Edit),
                item = ConfirmationRoute.Args.Item.StringItem(
                    key = "name",
                    title = scope.translate(Res.string.account_name),
                    value = profile.name,
                    canBeEmpty = true,
                ),
                title = scope.translate(Res.string.account_action_change_name_title),
            ) { name ->
                putAccountNameById(mapOf(accountId to name)).launchIn(scope.appScope)
            }
            scope.navigate(intent)
        },
    )
    val changeColor = FlatItemAction(
        id = "account.name.editColor",
        leading = iconSmall(Icons.Outlined.Edit, Icons.Outlined.ColorLens),
        trailing = { AccountColorSwatch(profile.accentColor) },
        title = Res.string.account_action_change_color_title.wrap(),
        onClick = {
            val intent = scope.createColorPickerDialogIntent(
                args = ColorPickerRoute.Args(color = profile.accentColor.dark),
            ) { color ->
                putAccountColorById(mapOf(accountId to color)).launchIn(scope.appScope)
            }
            scope.navigate(intent)
        },
    )
    return listOf(changeName, changeColor)
}

@Composable
private fun AccountColorSwatch(colors: AccentColors) {
    val color = if (MaterialTheme.colorScheme.isDark) colors.dark else colors.light
    Box(Modifier.size(24.dp).background(color.toColor(), CircleShape))
}

internal suspend fun accountNameItem(
    scope: RememberStateFlowScope,
    name: String,
    copyText: CopyText,
): VaultViewItem.Value = VaultViewItem.Value(
    id = AccountItemIds.NAME,
    title = scope.translate(Res.string.account_name),
    value = name,
    dropdown = buildContextItems {
        section {
            this += copyText.FlatItemAction(
                id = "account.name.copy",
                title = Res.string.copy.wrap(),
                value = name,
            )
        }
        section {
            this += LargeTypeRoute.showInLargeTypeActionOrNull(
                translator = scope,
                text = name,
                navigate = scope::navigate,
            )
            this += LargeTypeRoute.showInLargeTypeActionAndLockOrNull(
                translator = scope,
                text = name,
                navigate = scope::navigate,
            )
        }
    },
)
