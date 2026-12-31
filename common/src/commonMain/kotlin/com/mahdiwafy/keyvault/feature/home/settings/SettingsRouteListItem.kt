package com.mahdiwafy.keyvault.feature.home.settings

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Backup
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material.icons.outlined.ColorLens
import androidx.compose.material.icons.outlined.DeveloperBoard
import androidx.compose.material.icons.outlined.Devices
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.vector.ImageVector
import com.mahdiwafy.keyvault.common.service.flavor.FlavorConfig
import com.mahdiwafy.keyvault.feature.applink.AppLinkRoute
import com.mahdiwafy.keyvault.feature.home.settings.backups.AutomaticBackupsSettingsRoute
import com.mahdiwafy.keyvault.feature.home.settings.behavior.BehaviorSettingsRoute
import com.mahdiwafy.keyvault.feature.home.settings.debug.DebugSettingsRoute
import com.mahdiwafy.keyvault.feature.home.settings.developer.DeveloperSettingsRoute
import com.mahdiwafy.keyvault.feature.home.settings.notifications.NotificationsSettingsRoute
import com.mahdiwafy.keyvault.feature.home.settings.subscriptions.SubscriptionsSettingsRoute
import com.mahdiwafy.keyvault.feature.home.settings.watchtower.WatchtowerSettingsRoute
import com.mahdiwafy.keyvault.feature.localization.TextHolder
import com.mahdiwafy.keyvault.feature.navigation.Route
import com.mahdiwafy.keyvault.platform.CurrentPlatform
import com.mahdiwafy.keyvault.platform.util.hasAutofill
import com.mahdiwafy.keyvault.platform.util.isRelease
import org.koin.compose.koinInject

sealed interface SettingsRouteListItem {
    val id: String
}

data class SettingsRouteListSection(
    override val id: String,
    val title: TextHolder?,
) : SettingsRouteListItem

data class SettingsRouteListAction(
    override val id: String,
    val destination: SettingsDestination,
    val title: TextHolder,
    val text: TextHolder,
    val route: Route,
) : SettingsRouteListItem

@Composable
fun rememberSettingsRouteListItems(
    autofillRoute: Route,
    securityRoute: Route,
    uiRoute: Route,
    otherRoute: Route,
    includeAutofill: Boolean = CurrentPlatform.hasAutofill() || !isRelease,
    includeWatchtower: Boolean = true,
    includeDeveloper: Boolean = true,
    includeNotifications: Boolean = !isRelease,
    includeDebug: Boolean = !isRelease,
): List<SettingsRouteListItem> {
    val config = koinInject<FlavorConfig>()
    return remember(
        config,
        autofillRoute,
        securityRoute,
        uiRoute,
        otherRoute,
        includeAutofill,
        includeWatchtower,
        includeDeveloper,
        includeNotifications,
        includeDebug,
    ) {
        settingsCatalog(
            config = config,
            includeAutofill = includeAutofill,
            includeWatchtower = includeWatchtower,
            includeDeveloper = includeDeveloper,
            includeNotifications = includeNotifications,
            includeDebug = includeDebug,
        ).map { item ->
            when (item) {
                is SettingsCatalogItem.Section -> SettingsRouteListSection(
                    id = item.id,
                    title = null,
                )
                is SettingsCatalogItem.Action -> SettingsRouteListAction(
                    id = item.id,
                    destination = item.destination,
                    title = TextHolder.Res(item.title),
                    text = TextHolder.Res(item.text),
                    route = item.destination.route(autofillRoute, securityRoute, uiRoute, otherRoute),
                )
            }
        }
    }
}

/** The outlined icon of a destination; see [tileIcon] for the settings list tiles. */
fun SettingsDestination.icon(): ImageVector? = when (this) {
    SettingsDestination.SUBSCRIPTION -> null
    SettingsDestination.AUTOFILL -> Icons.Outlined.AutoAwesome
    SettingsDestination.SECURITY -> Icons.Outlined.Lock
    SettingsDestination.AUTOMATIC_BACKUPS -> Icons.Outlined.Backup
    SettingsDestination.APP_LINK -> Icons.Outlined.Devices
    SettingsDestination.DEVELOPER -> Icons.Outlined.Code
    SettingsDestination.WATCHTOWER -> Icons.Outlined.Security
    SettingsDestination.NOTIFICATIONS -> Icons.Outlined.Notifications
    SettingsDestination.DISPLAY -> Icons.Outlined.ColorLens
    SettingsDestination.BEHAVIOR -> Icons.Outlined.Tune
    SettingsDestination.DEBUG -> Icons.Outlined.DeveloperBoard
    SettingsDestination.ABOUT -> Icons.Outlined.Info
}

private fun SettingsDestination.route(
    autofillRoute: Route,
    securityRoute: Route,
    uiRoute: Route,
    otherRoute: Route,
): Route = when (this) {
    SettingsDestination.SUBSCRIPTION -> SubscriptionsSettingsRoute
    SettingsDestination.AUTOFILL -> autofillRoute
    SettingsDestination.SECURITY -> securityRoute
    SettingsDestination.AUTOMATIC_BACKUPS -> AutomaticBackupsSettingsRoute
    SettingsDestination.APP_LINK -> AppLinkRoute
    SettingsDestination.DEVELOPER -> DeveloperSettingsRoute
    SettingsDestination.WATCHTOWER -> WatchtowerSettingsRoute
    SettingsDestination.NOTIFICATIONS -> NotificationsSettingsRoute
    SettingsDestination.DISPLAY -> uiRoute
    SettingsDestination.BEHAVIOR -> BehaviorSettingsRoute
    SettingsDestination.DEBUG -> DebugSettingsRoute
    SettingsDestination.ABOUT -> otherRoute
}
