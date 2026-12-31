package com.mahdiwafy.keyvault.wear.feature.settings

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.wear.compose.foundation.lazy.items
import androidx.wear.compose.material3.SurfaceTransformation
import androidx.wear.compose.material3.lazy.transformedHeight
import com.mahdiwafy.keyvault.feature.home.settings.SettingsRouteListAction
import com.mahdiwafy.keyvault.feature.home.settings.SettingsRouteListSection
import com.mahdiwafy.keyvault.feature.home.settings.accounts.accountListScreenState
import com.mahdiwafy.keyvault.feature.home.settings.accounts.model.AccountItem
import com.mahdiwafy.keyvault.feature.home.settings.autofill.AutofillSettingsRouteFactory
import com.mahdiwafy.keyvault.feature.home.settings.display.UiSettingsRouteFactory
import com.mahdiwafy.keyvault.feature.home.settings.icon
import com.mahdiwafy.keyvault.feature.home.settings.other.OtherSettingsRouteFactory
import com.mahdiwafy.keyvault.feature.home.settings.rememberSettingsRouteListItems
import com.mahdiwafy.keyvault.feature.home.settings.security.SecuritySettingsRouteFactory
import com.mahdiwafy.keyvault.feature.navigation.LocalNavigationController
import com.mahdiwafy.keyvault.feature.navigation.NavigationIntent
import com.mahdiwafy.keyvault.feature.navigation.Route
import com.mahdiwafy.keyvault.feature.navigation.registerRouteResultReceiver
import com.mahdiwafy.keyvault.feature.permissions.rememberLocalNetworkPermissionHint
import com.mahdiwafy.keyvault.platform.util.isRelease
import com.mahdiwafy.keyvault.res.Res
import com.mahdiwafy.keyvault.res.settings_main_header_title
import com.mahdiwafy.keyvault.ui.ContextItem
import com.mahdiwafy.keyvault.wear.feature.auth.WearLoginMethodRoute
import com.mahdiwafy.keyvault.wear.ui.WEAR_SCAFFOLD_HEADER_KEY
import com.mahdiwafy.keyvault.wear.ui.WearScaffoldScreen
import com.mahdiwafy.keyvault.wear.ui.rememberWearNavigationListScrollState
import kotlin.getValue
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.koinInject

@Composable
fun WearSettingsScreen() {
    val controller by rememberUpdatedState(LocalNavigationController.current)
    val autofillSettingsRouteFactory = koinInject<AutofillSettingsRouteFactory>()
    val securitySettingsRouteFactory = koinInject<SecuritySettingsRouteFactory>()
    val uiSettingsRouteFactory = koinInject<UiSettingsRouteFactory>()
    val otherSettingsRouteFactory = koinInject<OtherSettingsRouteFactory>()

    val accountListStateWrapper = accountListScreenState(
        rootRouterName = null,
    )
    val accountListState = remember(accountListStateWrapper) {
        accountListStateWrapper.unwrap(
            onAddAccount = { option ->
                val route = registerRouteResultReceiver(
                    WearLoginMethodRoute(option.accountType),
                ) {
                    controller.queue(NavigationIntent.Pop)
                }
                controller.queue(NavigationIntent.NavigateToRoute(route))
            },
        )
    }

    val securityRoute = remember(securitySettingsRouteFactory) {
        securitySettingsRouteFactory.create()
    }
    val autofillRoute = remember(autofillSettingsRouteFactory) {
        autofillSettingsRouteFactory.create()
    }
    val uiRoute = remember(uiSettingsRouteFactory) {
        uiSettingsRouteFactory.create()
    }
    val otherRoute = remember(otherSettingsRouteFactory) {
        otherSettingsRouteFactory.create()
    }

    val items = rememberWearSettingsItems(
        accountsRaw = accountListState.items,
        addNewAccountOptions = accountListState.addNewAccountOptions,
        autofillRoute = autofillRoute,
        securityRoute = securityRoute,
        uiRoute = uiRoute,
        otherRoute = otherRoute,
    )

    val navigationController by rememberUpdatedState(LocalNavigationController.current)
    val localNetworkPermission = rememberLocalNetworkPermissionHint()
    val hasLocalNetworkPermission = localNetworkPermission != null
    val listKeys = remember(hasLocalNetworkPermission, items) {
        buildList(items.size + 2) {
            add(WEAR_SCAFFOLD_HEADER_KEY)
            if (hasLocalNetworkPermission) {
                add(LOCAL_NETWORK_PERMISSION_KEY)
            }
            items.forEach { add(it.id) }
        }
    }
    val listState = rememberWearNavigationListScrollState(
        listKeys = listKeys,
    )
    WearScaffoldScreen(
        title = stringResource(Res.string.settings_main_header_title),
        listState = listState,
    ) { transformationSpec ->
        localNetworkPermission?.let { permission ->
            item(LOCAL_NETWORK_PERMISSION_KEY) {
                WearLocalNetworkPermissionAction(
                    modifier = Modifier
                        .fillMaxWidth()
                        .transformedHeight(this, transformationSpec),
                    permission = permission,
                    transformation = SurfaceTransformation(transformationSpec),
                )
            }
        }
        items(
            items = items,
            key = { it.id },
            contentType = { it.contentType },
        ) {
            when (it) {
                is WearSettingsListItem -> {
                    WearSettingsListItem(
                        modifier = Modifier
                            .fillMaxWidth()
                            .transformedHeight(this, transformationSpec),
                        item = it,
                        onClick = {
                            val intent = NavigationIntent.NavigateToRoute(it.route)
                            navigationController.queue(intent)
                        },
                        transformation = SurfaceTransformation(transformationSpec),
                    )
                }

                is WearSettingsListSection -> {
                    WearSettingsListSection(
                        modifier = Modifier
                            .fillMaxWidth()
                            .transformedHeight(this, transformationSpec),
                        item = it,
                        transformation = SurfaceTransformation(transformationSpec),
                    )
                }

                is WearSettingsListAccountItem -> {
                    WearSettingsListAccountItem(
                        modifier = Modifier
                            .fillMaxWidth()
                            .transformedHeight(this, transformationSpec),
                        item = it,
                        transformation = SurfaceTransformation(transformationSpec),
                    )
                }

                is WearSettingsListAccountAdd -> {
                    WearSettingsListAccountAdd(
                        modifier = Modifier
                            .fillMaxWidth()
                            .transformedHeight(this, transformationSpec),
                        item = it,
                        transformation = SurfaceTransformation(transformationSpec),
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun rememberWearSettingsItems(
    accountsRaw: List<AccountItem>,
    addNewAccountOptions: List<ContextItem>,
    autofillRoute: Route,
    securityRoute: Route,
    uiRoute: Route,
    otherRoute: Route,
): List<WearSettingsListItemBase> {
    val accounts = remember(accountsRaw, addNewAccountOptions) {
        accountsRaw
            .mapNotNull { item ->
                if (item !is AccountItem.Item) {
                    return@mapNotNull null
                }
                WearSettingsListAccountItem(
                    id = "account." + item.id,
                    item = item,
                )
            } + WearSettingsListAccountAdd(
                id = "account.new",
                actions = addNewAccountOptions,
            )
    }
    val routeItems = rememberSettingsRouteListItems(
        autofillRoute = autofillRoute,
        securityRoute = securityRoute,
        uiRoute = uiRoute,
        otherRoute = otherRoute,
        includeAutofill = true,
        includeWatchtower = !isRelease,
        includeDeveloper = !isRelease,
        includeNotifications = false,
        includeDebug = !isRelease,
    )
    val items = remember(
        accounts,
        routeItems,
    ) {
        val routeSettingsItems = routeItems
            .map { item ->
                when (item) {
                    is SettingsRouteListSection -> WearSettingsListSection(
                        id = item.id,
                        title = item.title,
                    )

                    is SettingsRouteListAction -> WearSettingsListItem(
                        id = item.id,
                        title = item.title,
                        text = item.text,
                        icon = item.destination.icon(),
                        route = item.route,
                    )
                }
            }
        accounts + routeSettingsItems
    }
    return items
}

private const val LOCAL_NETWORK_PERMISSION_KEY = "local_network_permission"
