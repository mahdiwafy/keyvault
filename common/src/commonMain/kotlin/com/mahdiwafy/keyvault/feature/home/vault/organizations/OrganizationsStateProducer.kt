package com.mahdiwafy.keyvault.feature.home.vault.organizations

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Info
import androidx.compose.runtime.Composable
import arrow.core.partially1
import com.mahdiwafy.keyvault.common.model.AccountId
import com.mahdiwafy.keyvault.common.model.DCollection
import com.mahdiwafy.keyvault.common.model.DOrganization
import com.mahdiwafy.keyvault.common.model.DSecret
import com.mahdiwafy.keyvault.common.model.Loadable
import com.mahdiwafy.keyvault.common.model.getShapeState
import com.mahdiwafy.keyvault.common.usecase.GetCanWrite
import com.mahdiwafy.keyvault.common.usecase.GetCiphers
import com.mahdiwafy.keyvault.common.usecase.GetCollections
import com.mahdiwafy.keyvault.common.usecase.GetOrganizations
import com.mahdiwafy.keyvault.common.util.StringComparatorIgnoreCase
import com.mahdiwafy.keyvault.feature.home.vault.VaultRoute
import com.mahdiwafy.keyvault.feature.home.vault.VaultRouteFactory
import com.mahdiwafy.keyvault.feature.home.vault.by
import com.mahdiwafy.keyvault.feature.home.vault.collections.CollectionsRoute
import com.mahdiwafy.keyvault.feature.home.vault.collections.CollectionsRouteFactory
import com.mahdiwafy.keyvault.feature.home.vault.collections.CollectionsState
import com.mahdiwafy.keyvault.feature.home.vault.model.VaultItemIcon
import com.mahdiwafy.keyvault.feature.home.vault.model.short
import com.mahdiwafy.keyvault.feature.home.vault.organization.OrganizationRoute
import com.mahdiwafy.keyvault.feature.home.vault.search.sort.AlphabeticalSort
import com.mahdiwafy.keyvault.feature.localization.wrap
import com.mahdiwafy.keyvault.feature.navigation.NavigationIntent
import com.mahdiwafy.keyvault.feature.navigation.state.RememberStateFlowScope
import com.mahdiwafy.keyvault.feature.navigation.state.onClick
import com.mahdiwafy.keyvault.feature.navigation.state.produceScreenState
import com.mahdiwafy.keyvault.feature.search.search.mapListShape
import com.mahdiwafy.keyvault.res.*
import com.mahdiwafy.keyvault.res.Res
import com.mahdiwafy.keyvault.ui.FlatItemAction
import com.mahdiwafy.keyvault.ui.Selection
import com.mahdiwafy.keyvault.ui.buildContextItems
import com.mahdiwafy.keyvault.ui.icons.ChevronIcon
import com.mahdiwafy.keyvault.ui.icons.KeyVaultCipher
import com.mahdiwafy.keyvault.ui.icons.KeyVaultCollection
import com.mahdiwafy.keyvault.ui.selection.SelectionItem
import com.mahdiwafy.keyvault.ui.selection.deselect
import com.mahdiwafy.keyvault.ui.selection.selectionHandle
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.shareIn
import org.koin.compose.currentKoinScope

@Composable
fun organizationsScreenState(
    args: OrganizationsRoute.Args,
) = with(currentKoinScope()) {
    organizationsScreenState(
        args = args,
        getOrganizations = get(),
        getCollections = get(),
        getCiphers = get(),
        getCanWrite = get(),
        vaultRouteFactory = get(),
        collectionsRouteFactory = get(),
    )
}

@Composable
fun organizationsScreenState(
    args: OrganizationsRoute.Args,
    getOrganizations: GetOrganizations,
    getCollections: GetCollections,
    getCiphers: GetCiphers,
    getCanWrite: GetCanWrite,
    vaultRouteFactory: VaultRouteFactory,
    collectionsRouteFactory: CollectionsRouteFactory,
): OrganizationsState = produceScreenState(
    key = "organizations",
    initial = OrganizationsState(),
    args = arrayOf(
        args,
        getOrganizations,
        getCollections,
        getCiphers,
        getCanWrite,
    ),
) {
    organizationsScreenStateProducer(
        args = args,
        getOrganizations = getOrganizations,
        getCollections = getCollections,
        getCiphers = getCiphers,
        getCanWrite = getCanWrite,
        vaultRouteFactory = vaultRouteFactory,
        collectionsRouteFactory = collectionsRouteFactory,
    )
}

suspend fun RememberStateFlowScope.organizationsScreenStateProducer(
    args: OrganizationsRoute.Args,
    getOrganizations: GetOrganizations,
    getCollections: GetCollections,
    getCiphers: GetCiphers,
    getCanWrite: GetCanWrite,
    vaultRouteFactory: VaultRouteFactory,
    collectionsRouteFactory: CollectionsRouteFactory,
): Flow<OrganizationsState> {
    data class OrganizationWithCiphers(
        val organization: DOrganization,
        val collections: List<DCollection>,
        val ciphers: List<DSecret>,
    )

    val organizationsComparator = Comparator { a: DOrganization, b: DOrganization ->
        AlphabeticalSort.compareStr(a.name, b.name)
    }
    val organizationsFlow = getOrganizations()
        .map { organizations ->
            organizations
                .filter { it.accountId == args.accountId.id }
                .sortedWith(organizationsComparator)
        }
        .shareIn(screenScope, SharingStarted.Lazily, replay = 1)
    val collectionsMapByOrganizationIdFlow = getCollections()
        .map { collections ->
            collections
                .groupBy { it.organizationId }
        }
        .distinctUntilChanged()
    val ciphersMapByOrganizationIdFlow = getCiphers()
        .map { ciphers ->
            ciphers
                .filter { it.deletedDate == null }
                .groupBy { it.organizationId }
        }
        .distinctUntilChanged()
    val organizationsWithCiphersFlow = combine(
        organizationsFlow,
        collectionsMapByOrganizationIdFlow,
        ciphersMapByOrganizationIdFlow,
    ) { organizations, collectionsMapByOrganizationId, ciphersMapByOrganizationId ->
        organizations
            .map { organization ->
                val collections = collectionsMapByOrganizationId[organization.id].orEmpty()
                val ciphers = ciphersMapByOrganizationId[organization.id].orEmpty()
                OrganizationWithCiphers(
                    organization = organization,
                    collections = collections,
                    ciphers = ciphers,
                )
            }
    }

    val selectionHandle = selectionHandle("selection")
    val selectedOrganizationsWithCiphersFlow = organizationsWithCiphersFlow
        .combine(selectionHandle.idsFlow) { organizationsWithCiphers, selectedOrganizationIds ->
            selectedOrganizationIds
                .mapNotNull { selectedOrganizationId ->
                    val organizationWithCiphers = organizationsWithCiphers
                        .firstOrNull { it.organization.id == selectedOrganizationId }
                        ?: return@mapNotNull null
                    selectedOrganizationId to organizationWithCiphers
                }
                .toMap()
        }
        .distinctUntilChanged()
        .shareIn(screenScope, SharingStarted.Lazily, replay = 1)

    val selectionFlow = combine(
        organizationsFlow
            .map { organizations ->
                organizations
                    .map { it.id }
                    .toSet()
            }
            .distinctUntilChanged(),
        selectedOrganizationsWithCiphersFlow,
        getCanWrite(),
    ) { organizationsIds, selectedOrganizations, canWrite ->
        if (selectedOrganizations.isEmpty()) {
            return@combine null
        }

        val selectedOrganizationIds = selectedOrganizations.keys
        val actions = mutableListOf<FlatItemAction>()
        Selection(
            count = selectedOrganizations.size,
            actions = actions.toImmutableList(),
            onSelectAll = selectionHandle::setSelection
                .partially1(organizationsIds)
                .takeIf {
                    organizationsIds.size > selectedOrganizationIds.size
                },
            onClear = selectionHandle::clearSelection,
            items = {
                selectedOrganizations.values
                    .map {
                        val organization = it.organization
                        SelectionItem(
                            key = organization.id,
                            title = organization.name,
                            icon = VaultItemIcon.TextIcon.short(organization.name),
                            accent = organization.accentColor,
                        )
                    }
                    .sortedWith(StringComparatorIgnoreCase { it.title })
                    .toImmutableList()
            },
            onDeselect = selectionHandle::deselect,
        )
    }
    val contentFlow = combine(
        organizationsWithCiphersFlow,
        selectedOrganizationsWithCiphersFlow,
        getCanWrite(),
    ) { organizationsWithCiphers, selectedOrganizationIds, canWrite ->
        val selecting = selectedOrganizationIds.isNotEmpty()
        val items = organizationsWithCiphers
            .map { organizationWithCiphers ->
                val organization = organizationWithCiphers.organization
                val collections = organizationWithCiphers.collections
                val ciphers = organizationWithCiphers.ciphers
                val selected = organization.id in selectedOrganizationIds

                val actions = buildContextItems {
                    section {
                        // An option to view all the items that belong
                        // to this cipher.
                        if (ciphers.isNotEmpty()) {
                            this += FlatItemAction(
                                id = "organization.${organization.id}.viewItems",
                                icon = Icons.Outlined.KeyVaultCipher,
                                title = Res.string.items.wrap(),
                                trailing = {
                                    ChevronIcon()
                                },
                                onClick = onClick {
                                    val route = vaultRouteFactory.by(
                                        organization = organization,
                                    )
                                    val intent = NavigationIntent.NavigateToRoute(route)
                                    navigate(intent)
                                },
                            )
                        }
                        // An option to view all the items that belong
                        // to this cipher.
                        if (collections.isNotEmpty()) {
                            this += FlatItemAction(
                                id = "organization.${organization.id}.viewCollections",
                                icon = Icons.Outlined.KeyVaultCollection,
                                title = Res.string.collections.wrap(),
                                trailing = {
                                    ChevronIcon()
                                },
                                onClick = {
                                    val route = collectionsRouteFactory.create(
                                        args = CollectionsRoute.Args(
                                            accountId = organization.accountId.let(::AccountId),
                                            organizationId = organization.id,
                                        ),
                                    )
                                    val intent = NavigationIntent.NavigateToRoute(route)
                                    navigate(intent)
                                },
                            )
                        }
                    }
                    section {
                        this += FlatItemAction(
                            id = "organization.${organization.id}.info",
                            icon = Icons.Outlined.Info,
                            title = Res.string.info.wrap(),
                            onClick = {
                                val intent = NavigationIntent.NavigateToRoute(
                                    OrganizationRoute(
                                        args = OrganizationRoute.Args(
                                            organizationId = organization.id,
                                        ),
                                    ),
                                )
                                navigate(intent)
                            },
                        )
                    }
                }
                OrganizationsState.Content.Item(
                    key = organization.id,
                    title = organization.name,
                    accentColors = organization.accentColor,
                    ciphers = organizationWithCiphers.ciphers.size,
                    selecting = selecting,
                    selected = selected,
                    onViewItemsClick = onClick {
                        val route = vaultRouteFactory.by(
                            organization = organization,
                        )
                        val intent = NavigationIntent.NavigateToRoute(route)
                        navigate(intent)
                    },
                    actions = actions.toImmutableList(),
                    onClick = if (selecting) {
                        // lambda
                        selectionHandle::toggleSelection.partially1(organization.id)
                    } else {
                        null
                    },
                    onLongClick = if (selecting) {
                        null
                    } else {
                        // lambda
                        selectionHandle::toggleSelection.partially1(organization.id)
                    },
                )
            }
            .toList()
        val itemsReShaped = items
            .mapListShape()
            .toImmutableList()
        OrganizationsState.Content(
            items = itemsReShaped,
        )
    }
    return combine(
        selectionFlow,
        contentFlow,
    ) { selection, content ->
        OrganizationsState(
            selection = selection,
            content = Loadable.Ok(content),
        )
    }
}
