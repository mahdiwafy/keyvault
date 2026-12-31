package com.mahdiwafy.keyvault.feature.applink

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Cloud
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.runtime.Composable
import com.mahdiwafy.keyvault.common.model.DAppLinkState
import com.mahdiwafy.keyvault.common.model.DAppLinkSyncCategory
import com.mahdiwafy.keyvault.common.model.DAppLinkThisDevice
import com.mahdiwafy.keyvault.common.model.Loadable
import com.mahdiwafy.keyvault.common.model.P2pGroupId
import com.mahdiwafy.keyvault.common.usecase.ConfirmAccessByPasswordUseCase
import com.mahdiwafy.keyvault.common.usecase.DateFormatter
import com.mahdiwafy.keyvault.common.usecase.GetAppLinkState
import com.mahdiwafy.keyvault.common.usecase.GetAppLinkSyncCategories
import com.mahdiwafy.keyvault.common.usecase.GetAppLinkThisDevice
import com.mahdiwafy.keyvault.common.usecase.GetPurchased
import com.mahdiwafy.keyvault.common.usecase.PutAppLinkDeviceLabel
import com.mahdiwafy.keyvault.common.usecase.PutAppLinkSyncCategory
import com.mahdiwafy.keyvault.feature.auth.keyvault.pairing.pairingMethodActions
import com.mahdiwafy.keyvault.feature.auth.keyvault.translateKeyVaultRelayName
import com.mahdiwafy.keyvault.feature.confirmation.ConfirmationRoute
import com.mahdiwafy.keyvault.feature.confirmation.ConfirmationRouteFactory
import com.mahdiwafy.keyvault.feature.confirmation.createConfirmationDialogIntent
import com.mahdiwafy.keyvault.feature.keyvaultsync.devices.KeyVaultDevicesState
import com.mahdiwafy.keyvault.feature.keyvaultsync.devices.KeyVaultDevicesTarget
import com.mahdiwafy.keyvault.feature.keyvaultsync.devices.KeyVaultDevicesTexts
import com.mahdiwafy.keyvault.feature.keyvaultsync.devices.KeyVaultDevicesUseCases
import com.mahdiwafy.keyvault.feature.keyvaultsync.devices.keyvaultDevicesStateProducer
import com.mahdiwafy.keyvault.feature.keyvaultsync.devices.keyvaultDevicesUseCases
import com.mahdiwafy.keyvault.feature.localization.TextHolder
import com.mahdiwafy.keyvault.feature.localization.wrap
import com.mahdiwafy.keyvault.feature.navigation.NavigationIntent
import com.mahdiwafy.keyvault.feature.navigation.state.RememberStateFlowScope
import com.mahdiwafy.keyvault.feature.navigation.state.onClick
import com.mahdiwafy.keyvault.feature.navigation.state.produceScreenState
import com.mahdiwafy.keyvault.feature.p2psync.model.DeviceRecordRules
import com.mahdiwafy.keyvault.platform.CurrentPlatform
import com.mahdiwafy.keyvault.provider.keyvault.canPairThroughRelay
import com.mahdiwafy.keyvault.provider.keyvault.keyvaultPlatformName
import com.mahdiwafy.keyvault.res.Res
import com.mahdiwafy.keyvault.res.app_link_connection_lan_off
import com.mahdiwafy.keyvault.res.app_link_connection_title
import com.mahdiwafy.keyvault.res.app_link_device_name_error_invalid
import com.mahdiwafy.keyvault.res.app_link_device_name_label
import com.mahdiwafy.keyvault.res.app_link_device_name_rename_text
import com.mahdiwafy.keyvault.res.app_link_link_another_device
import com.mahdiwafy.keyvault.res.app_link_remove_confirm_text
import com.mahdiwafy.keyvault.res.app_link_sync_watchtower_read_title
import com.mahdiwafy.keyvault.res.app_link_unlink_confirm_text
import com.mahdiwafy.keyvault.res.app_link_unlink_text
import com.mahdiwafy.keyvault.res.app_link_unlink_title
import com.mahdiwafy.keyvault.res.emailrelay_list_header_title
import com.mahdiwafy.keyvault.res.privilegedapps_list_header_title
import com.mahdiwafy.keyvault.res.rename
import com.mahdiwafy.keyvault.res.urlblock_list_header_title
import com.mahdiwafy.keyvault.res.urloverride_list_header_title
import com.mahdiwafy.keyvault.res.wordlist_list_header_title
import com.mahdiwafy.keyvault.ui.FlatItemAction
import com.mahdiwafy.keyvault.ui.buildContextItems
import com.mahdiwafy.keyvault.ui.icons.icon
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toPersistentList
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import org.koin.compose.currentKoinScope

/** The devices of the link of this app, as the devices screen shows them. */
val AppLinkDevicesTarget = KeyVaultDevicesTarget(
    groupId = P2pGroupId.AppLink,
    addDeviceRoute = ::AppLinkPairRoute,
    texts = KeyVaultDevicesTexts(
        addDeviceTitle = Res.string.app_link_link_another_device,
        removeConfirmText = Res.string.app_link_remove_confirm_text,
        leaveTitle = Res.string.app_link_unlink_title,
        leaveText = Res.string.app_link_unlink_text,
        leaveConfirmText = Res.string.app_link_unlink_confirm_text,
    ),
)

@Composable
fun produceAppLinkScreenState(): Loadable<AppLinkState> = with(currentKoinScope()) {
    produceAppLinkScreenState(
        useCases = AppLinkUseCases(
            getAppLinkState = get(),
            getAppLinkSyncCategories = get(),
            putAppLinkSyncCategory = get(),
            getAppLinkThisDevice = get(),
            putAppLinkDeviceLabel = get(),
            getPurchased = get(),
        ),
        confirmationRouteFactory = get(),
    )
}

/** The use cases the linked devices screen reads and changes this device with. */
data class AppLinkUseCases(
    val getAppLinkState: GetAppLinkState,
    val getAppLinkSyncCategories: GetAppLinkSyncCategories,
    val putAppLinkSyncCategory: PutAppLinkSyncCategory,
    val getAppLinkThisDevice: GetAppLinkThisDevice,
    val putAppLinkDeviceLabel: PutAppLinkDeviceLabel,
    val getPurchased: GetPurchased,
)

@Composable
fun produceAppLinkScreenState(
    useCases: AppLinkUseCases,
    confirmationRouteFactory: ConfirmationRouteFactory,
): Loadable<AppLinkState> = produceScreenState(
    initial = Loadable.Loading,
    key = "app_link",
    args = arrayOf(
        useCases,
        confirmationRouteFactory,
    ),
) {
    appLinkStateProducer(
        useCases = useCases,
        confirmationRouteFactory = confirmationRouteFactory,
    )
}

/**
 * Emits whether this app may link devices with the relay of [thisDeviceFlow] and its
 * purchase status.
 */
internal fun appLinkCanLinkFlow(
    getPurchased: GetPurchased,
    thisDeviceFlow: Flow<DAppLinkThisDevice>,
): Flow<Boolean> = combine(
    getPurchased(),
    thisDeviceFlow,
) { premium, device ->
    canPairThroughRelay(premium, device.network.relayUrl)
}

/**
 * Asks for a new name of this device, [label] now, and hands it to [onRename]. The name must
 * be one every device takes, see [DeviceRecordRules.isValidLabel].
 */
private suspend fun RememberStateFlowScope.appLinkRenameIntent(
    confirmationRouteFactory: ConfirmationRouteFactory,
    label: String,
    onRename: (String) -> Unit,
): NavigationIntent {
    // The check runs on every keystroke, so its text is formatted once.
    val invalid = TextHolder.Value(
        translate(Res.string.app_link_device_name_error_invalid, DeviceRecordRules.MAX_LABEL_LENGTH),
    )
    return createConfirmationDialogIntent(
        confirmationRouteFactory = confirmationRouteFactory,
        icon = icon(Icons.Outlined.Edit),
        item = ConfirmationRoute.Args.Item.StringItem(
            key = RENAME_LABEL_KEY,
            title = translate(Res.string.app_link_device_name_label),
            value = label,
            description = translate(Res.string.app_link_device_name_rename_text),
            canBeEmpty = false,
        ),
        title = translate(Res.string.rename),
        validate = { values ->
            val newLabel = (values[RENAME_LABEL_KEY] as? String).orEmpty().trim()
            // A blank name has an error of its own.
            val valid = newLabel.isEmpty() || DeviceRecordRules.isValidLabel(newLabel)
            if (valid) emptyMap() else mapOf(RENAME_LABEL_KEY to invalid)
        },
        onSuccess = onRename,
    )
}

private const val RENAME_LABEL_KEY = "label"

/** What this device syncs; a switch can not change while another change is saved. */
private fun appLinkCategoriesFlow(
    getAppLinkSyncCategories: GetAppLinkSyncCategories,
    isSavingFlow: Flow<Boolean>,
    onCategoryChange: (DAppLinkSyncCategory, Boolean) -> Unit,
) = combine(
    getAppLinkSyncCategories(),
    isSavingFlow,
) { enabled, isSaving ->
    DAppLinkSyncCategory.entries
        .map { category ->
            AppLinkState.Category(
                category = category,
                title = category.title(),
                checked = enabled[category] ?: true,
                onCheckedChange = if (isSaving) {
                    null
                } else {
                    // lambda
                    { value: Boolean ->
                        onCategoryChange(category, value)
                    }
                },
            )
        }
        .toPersistentList()
}

/** What this device's section does, as a menu. */
private fun appLinkThisDeviceDropdown(
    onRename: () -> Unit,
    onConnection: () -> Unit,
) = buildContextItems {
    this += FlatItemAction(
        id = "rename",
        icon = Icons.Outlined.Edit,
        title = Res.string.rename.wrap(),
        onClick = onRename,
    )
    this += FlatItemAction(
        id = "connection",
        icon = Icons.Outlined.Cloud,
        title = Res.string.app_link_connection_title.wrap(),
        onClick = onConnection,
    )
}

fun RememberStateFlowScope.appLinkStateProducer(
    useCases: AppLinkUseCases,
    confirmationRouteFactory: ConfirmationRouteFactory,
): Flow<Loadable<AppLinkState>> {
    val executor = screenExecutor()
    val renameExecutor = screenExecutor()
    // Both this device's card and whether it may link read this device.
    val appLinkThisDeviceFlow = useCases.getAppLinkThisDevice()
        .shareInScreenScope()
    val canLinkFlow = appLinkCanLinkFlow(useCases.getPurchased, appLinkThisDeviceFlow)

    fun onPair(scan: Boolean) {
        val route = AppLinkPairRoute(scan = scan)
        navigate(NavigationIntent.NavigateToRoute(route))
    }

    val linkActions = pairingMethodActions(::onPair)

    fun onCategoryChange(category: DAppLinkSyncCategory, enabled: Boolean) {
        val io = useCases.putAppLinkSyncCategory(category, enabled)
        executor.execute(io)
    }

    suspend fun onRename(label: String) {
        val intent = appLinkRenameIntent(confirmationRouteFactory, label) { newLabel ->
            val io = useCases.putAppLinkDeviceLabel(newLabel)
            renameExecutor.execute(io)
        }
        navigate(intent)
    }

    fun onConnection() {
        navigate(NavigationIntent.NavigateToRoute(AppLinkConnectionRoute))
    }

    val platform = CurrentPlatform.keyvaultPlatformName()
    val thisDeviceFlow = appLinkThisDeviceFlow
        .map { device ->
            val onRenameClick = onClick { onRename(device.label) }
            AppLinkState.ThisDevice(
                label = device.label,
                platform = platform,
                relayText = translateKeyVaultRelayName(device.network),
                lanText = translate(Res.string.app_link_connection_lan_off)
                    .takeUnless { device.network.allowLan },
                onRename = onRenameClick,
                onConnection = ::onConnection,
                dropdown = appLinkThisDeviceDropdown(
                    onRename = onRenameClick,
                    onConnection = ::onConnection,
                ),
            )
        }
    val categoriesFlow = appLinkCategoriesFlow(
        getAppLinkSyncCategories = useCases.getAppLinkSyncCategories,
        isSavingFlow = executor.isExecutingFlow,
        onCategoryChange = ::onCategoryChange,
    )
    return combine(
        useCases.getAppLinkState(),
        thisDeviceFlow,
        categoriesFlow,
        canLinkFlow,
    ) { linkState, thisDevice, categories, canLink ->
        val content = when (linkState) {
            DAppLinkState.NotLinked,
            DAppLinkState.Alone,
            -> AppLinkState.Content.Unlinked(
                linkActions = linkActions.takeIf { canLink } ?: persistentListOf(),
            )

            is DAppLinkState.Linked,
            DAppLinkState.Removed,
            -> AppLinkState.Content.Linked
        }
        val state = AppLinkState(
            content = content,
            thisDevice = thisDevice,
            categories = categories,
            premiumRequired = !canLink,
        )
        Loadable.Ok(state)
    }
}

@Composable
fun produceAppLinkDevicesScreenState(): Loadable<KeyVaultDevicesState> = with(currentKoinScope()) {
    val useCases = keyvaultDevicesUseCases()
    val dateFormatter = get<DateFormatter>()
    val confirmationRouteFactory = get<ConfirmationRouteFactory>()
    val confirmAccessByPassword = get<ConfirmAccessByPasswordUseCase>()
    val getPurchased = get<GetPurchased>()
    val getAppLinkThisDevice = get<GetAppLinkThisDevice>()
    produceScreenState(
        initial = Loadable.Loading,
        key = "keyvault_devices:${AppLinkDevicesTarget.groupId.id}",
        args = arrayOf(
            useCases,
            dateFormatter,
            confirmationRouteFactory,
            confirmAccessByPassword,
            getPurchased,
            getAppLinkThisDevice,
        ),
    ) {
        appLinkDevicesStateProducer(
            useCases = useCases,
            dateFormatter = dateFormatter,
            confirmationRouteFactory = confirmationRouteFactory,
            confirmAccessByPassword = confirmAccessByPassword,
            getPurchased = getPurchased,
            getAppLinkThisDevice = getAppLinkThisDevice,
        )
    }
}

/**
 * The devices of the link of this app. Linking needs a purchase or a self-hosted relay;
 * removing a device needs the master password.
 */
suspend fun RememberStateFlowScope.appLinkDevicesStateProducer(
    useCases: KeyVaultDevicesUseCases,
    dateFormatter: DateFormatter,
    confirmationRouteFactory: ConfirmationRouteFactory,
    confirmAccessByPassword: ConfirmAccessByPasswordUseCase,
    getPurchased: GetPurchased,
    getAppLinkThisDevice: GetAppLinkThisDevice,
): Flow<Loadable<KeyVaultDevicesState>> = keyvaultDevicesStateProducer(
    target = AppLinkDevicesTarget,
    useCases = useCases,
    dateFormatter = dateFormatter,
    confirmationRouteFactory = confirmationRouteFactory,
    confirmAccessByPassword = confirmAccessByPassword,
    getCanAddDevice = {
        appLinkCanLinkFlow(getPurchased, getAppLinkThisDevice())
    },
)

private fun DAppLinkSyncCategory.title(): TextHolder = when (this) {
    DAppLinkSyncCategory.EMAIL_FORWARDERS -> TextHolder.Res(Res.string.emailrelay_list_header_title)
    DAppLinkSyncCategory.WORDLISTS -> TextHolder.Res(Res.string.wordlist_list_header_title)
    DAppLinkSyncCategory.URL_OVERRIDES -> TextHolder.Res(Res.string.urloverride_list_header_title)
    DAppLinkSyncCategory.URL_BLOCKS -> TextHolder.Res(Res.string.urlblock_list_header_title)
    DAppLinkSyncCategory.PRIVILEGED_APPS -> TextHolder.Res(Res.string.privilegedapps_list_header_title)
    DAppLinkSyncCategory.WATCHTOWER_READ -> TextHolder.Res(Res.string.app_link_sync_watchtower_read_title)
}
