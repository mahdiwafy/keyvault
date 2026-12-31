package com.mahdiwafy.keyvault.wear.feature.vault.organizations

import androidx.compose.material.icons.Icons
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.mahdiwafy.keyvault.common.model.map
import com.mahdiwafy.keyvault.feature.home.vault.organizations.OrganizationsRoute
import com.mahdiwafy.keyvault.feature.home.vault.organizations.OrganizationsState
import com.mahdiwafy.keyvault.feature.home.vault.organizations.organizationsScreenState
import com.mahdiwafy.keyvault.res.Res
import com.mahdiwafy.keyvault.res.items_n
import com.mahdiwafy.keyvault.res.organizations
import com.mahdiwafy.keyvault.res.organizations_empty_label
import com.mahdiwafy.keyvault.ui.icons.KeyVaultOrganization
import com.mahdiwafy.keyvault.wear.feature.vault.WearCategoryListScreen
import com.mahdiwafy.keyvault.wear.feature.vault.WearVaultRouteListItem
import org.jetbrains.compose.resources.stringResource

@Composable
fun WearOrganizationsScreen(
    args: OrganizationsRoute.Args,
) {
    val state = organizationsScreenState(
        args = args,
    )
    WearCategoryListScreen(
        icon = Icons.Outlined.KeyVaultOrganization,
        title = stringResource(Res.string.organizations),
        emptyLabel = stringResource(Res.string.organizations_empty_label),
        content = state.content.map { it.items },
        itemKey = { it.key },
    ) { item, modifier, transformation ->
        WearOrganizationsListItem(
            modifier = modifier,
            item = item,
            transformation = transformation,
        )
    }
}

@Composable
private fun WearOrganizationsListItem(
    item: OrganizationsState.Content.Item,
    modifier: Modifier = Modifier,
    transformation: androidx.wear.compose.material3.SurfaceTransformation? = null,
) {
    val text = run {
        val label = stringResource(Res.string.items_n, item.ciphers)
        label
    }
    WearVaultRouteListItem(
        modifier = modifier,
        title = item.title,
        text = text,
        onClick = item.onViewItemsClick,
        transformation = transformation,
    )
}
