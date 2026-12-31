package com.mahdiwafy.keyvault.feature.filter.util

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import com.mahdiwafy.keyvault.common.io.launchIn
import com.mahdiwafy.keyvault.common.model.DCipherFilter
import com.mahdiwafy.keyvault.common.service.filter.RemoveCipherFilterById
import com.mahdiwafy.keyvault.common.service.filter.RenameCipherFilter
import com.mahdiwafy.keyvault.common.service.filter.model.RenameCipherFilterRequest
import com.mahdiwafy.keyvault.feature.confirmation.ConfirmationRouteFactory
import com.mahdiwafy.keyvault.feature.confirmation.ConfirmationResult
import com.mahdiwafy.keyvault.feature.confirmation.ConfirmationRoute
import com.mahdiwafy.keyvault.feature.confirmation.createConfirmationDialogIntent
import com.mahdiwafy.keyvault.feature.confirmation.registerRouteResultReceiver
import com.mahdiwafy.keyvault.feature.filter.CipherFiltersRoute
import com.mahdiwafy.keyvault.feature.navigation.NavigationIntent
import com.mahdiwafy.keyvault.feature.navigation.registerRouteResultReceiver
import com.mahdiwafy.keyvault.feature.navigation.state.RememberStateFlowScope
import com.mahdiwafy.keyvault.feature.navigation.state.TranslatorScope
import com.mahdiwafy.keyvault.res.Res
import com.mahdiwafy.keyvault.res.*
import com.mahdiwafy.keyvault.ui.FlatItemAction
import com.mahdiwafy.keyvault.ui.icons.ChevronIcon
import com.mahdiwafy.keyvault.ui.icons.KeyVaultCipherFilter
import com.mahdiwafy.keyvault.ui.icons.KeyVaultWordlist
import com.mahdiwafy.keyvault.ui.icons.icon
import com.mahdiwafy.keyvault.ui.icons.iconSmall

object CipherFilterUtil {
    context(stateScope: RememberStateFlowScope)
    suspend fun onRename(
        confirmationRouteFactory: ConfirmationRouteFactory,
        renameCipherFilter: RenameCipherFilter,
        model: DCipherFilter,
    ) = with(stateScope) {
        val nameKey = "name"
        val nameItem = ConfirmationRoute.Args.Item.StringItem(
            key = nameKey,
            value = model.name,
            title = translate(Res.string.generic_name),
            type = ConfirmationRoute.Args.Item.StringItem.Type.Text,
            canBeEmpty = false,
        )

        val items = listOfNotNull(
            nameItem,
        )
        val route = confirmationRouteFactory.registerRouteResultReceiver(
            args = ConfirmationRoute.Args(
                icon = icon(
                    main = Icons.Outlined.KeyVaultCipherFilter,
                    secondary = Icons.Outlined.Edit,
                ),
                title = translate(Res.string.customfilters_edit_filter_title),
                items = items,
                docUrl = null,
            ),
        ) { result ->
            if (result is ConfirmationResult.Confirm) {
                val name = result.data[nameKey] as? String
                    ?: return@registerRouteResultReceiver

                val request = RenameCipherFilterRequest(
                    id = model.idRaw,
                    name = name,
                )
                renameCipherFilter(request)
                    .launchIn(appScope)
            }
        }
        val intent = NavigationIntent.NavigateToRoute(route)
        navigate(intent)
    }

    context(stateScope: RememberStateFlowScope)
    suspend fun onDeleteByItems(
        confirmationRouteFactory: ConfirmationRouteFactory,
        removeCipherFilterById: RemoveCipherFilterById,
        items: List<DCipherFilter>,
    ) = with(stateScope) {
        val title = if (items.size > 1) {
            translate(Res.string.customfilters_delete_many_confirmation_title)
        } else {
            translate(Res.string.customfilters_delete_one_confirmation_title)
        }
        val message = items
            .joinToString(separator = "\n") { it.name }
        val intent = createConfirmationDialogIntent(
            confirmationRouteFactory = confirmationRouteFactory,
            icon = icon(Icons.Outlined.Delete),
            title = title,
            message = message,
        ) {
            val ids = items
                .map { it.idRaw }
                .toSet()
            removeCipherFilterById(ids)
                .launchIn(appScope)
        }
        navigate(intent)
    }
}

context(stateScope: RememberStateFlowScope)
expect fun CipherFilterUtil.addShortcutActionOrNull(
    filter: DCipherFilter,
): FlatItemAction?
