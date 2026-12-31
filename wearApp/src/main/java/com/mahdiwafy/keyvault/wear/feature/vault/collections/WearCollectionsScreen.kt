package com.mahdiwafy.keyvault.wear.feature.vault.collections

import androidx.compose.material.icons.Icons
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.mahdiwafy.keyvault.common.model.Loadable
import com.mahdiwafy.keyvault.common.model.map
import com.mahdiwafy.keyvault.feature.home.vault.collections.CollectionsRoute
import com.mahdiwafy.keyvault.feature.home.vault.collections.CollectionsState
import com.mahdiwafy.keyvault.feature.home.vault.collections.collectionsScreenState
import com.mahdiwafy.keyvault.res.Res
import com.mahdiwafy.keyvault.res.collections
import com.mahdiwafy.keyvault.res.collections_empty_label
import com.mahdiwafy.keyvault.res.items_n
import com.mahdiwafy.keyvault.ui.icons.KeyVaultCollection
import com.mahdiwafy.keyvault.wear.feature.vault.WearCategoryListScreen
import com.mahdiwafy.keyvault.wear.feature.vault.WearVaultRouteListItem
import com.mahdiwafy.keyvault.wear.feature.vault.WearVaultRouteSectionItem
import org.jetbrains.compose.resources.stringResource

@Composable
fun WearCollectionsScreen(
    args: CollectionsRoute.Args,
) {
    val state = collectionsScreenState(
        args = args,
    )
    WearCategoryListScreen(
        icon = Icons.Outlined.KeyVaultCollection,
        title = stringResource(Res.string.collections),
        emptyLabel = stringResource(Res.string.collections_empty_label),
        content = state.content.map { it.items },
        itemKey = { it.key },
    ) { item, modifier, transformation ->
        WearCollectionsListItem(
            modifier = modifier,
            item = item,
            transformation = transformation,
        )
    }
}

@Composable
private fun WearCollectionsListItem(
    item: CollectionsState.Content.Item,
    modifier: Modifier = Modifier,
    transformation: androidx.wear.compose.material3.SurfaceTransformation? = null,
) = when (item) {
    is CollectionsState.Content.Item.Section -> WearVaultRouteSectionItem(
        modifier = modifier,
        text = item.text,
        transformation = transformation,
    )

    is CollectionsState.Content.Item.Collection -> {
        val text = run {
            val label = stringResource(Res.string.items_n, item.ciphers)

            // If there's an organization name then we want to show
            // both labels, otherwise only show the main one.
            val organizationName = item.organization?.name
                ?.takeIf { it.isNotBlank() }
            if (organizationName == null) {
                return@run label
            }
            "$label • $organizationName"
        }
        WearVaultRouteListItem(
            modifier = modifier,
            title = item.title,
            text = text,
            onClick = item.onViewItemsClick,
            transformation = transformation,
        )
    }
}
