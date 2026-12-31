package com.mahdiwafy.keyvault.feature.watchtower.alerts

import androidx.compose.runtime.Composable
import arrow.core.partially1
import com.mahdiwafy.keyvault.common.io.bind
import com.mahdiwafy.keyvault.common.io.effectTap
import com.mahdiwafy.keyvault.common.io.ioEffect
import com.mahdiwafy.keyvault.common.io.launchIn
import com.mahdiwafy.keyvault.common.model.CipherFilterContext
import com.mahdiwafy.keyvault.common.model.CipherId
import com.mahdiwafy.keyvault.common.model.DNotificationChannel
import com.mahdiwafy.keyvault.common.model.DOrganization
import com.mahdiwafy.keyvault.common.model.DSecret
import com.mahdiwafy.keyvault.common.model.DWatchtowerAlert
import com.mahdiwafy.keyvault.common.model.Loadable
import com.mahdiwafy.keyvault.common.model.filterCiphers
import com.mahdiwafy.keyvault.common.model.firstOrNull
import com.mahdiwafy.keyvault.common.model.getShapeState
import com.mahdiwafy.keyvault.common.model.isWatchtowerEligible
import com.mahdiwafy.keyvault.common.service.clipboard.ClipboardService
import com.mahdiwafy.keyvault.common.usecase.DateFormatter
import com.mahdiwafy.keyvault.common.usecase.DismissNotificationsByChannel
import com.mahdiwafy.keyvault.common.usecase.GetAppIcons
import com.mahdiwafy.keyvault.common.usecase.GetCiphers
import com.mahdiwafy.keyvault.common.usecase.GetConcealFields
import com.mahdiwafy.keyvault.common.usecase.GetOrganizations
import com.mahdiwafy.keyvault.common.usecase.GetProfiles
import com.mahdiwafy.keyvault.common.usecase.GetTotpCode
import com.mahdiwafy.keyvault.common.usecase.GetWatchtowerAlerts
import com.mahdiwafy.keyvault.common.usecase.GetWebsiteIcons
import com.mahdiwafy.keyvault.common.usecase.MarkAllWatchtowerAlertAsRead
import com.mahdiwafy.keyvault.common.usecase.MarkWatchtowerAlertsAsRead
import com.mahdiwafy.keyvault.common.usecase.filterHiddenProfiles
import com.mahdiwafy.keyvault.common.util.flow.persistingStateIn
import com.mahdiwafy.keyvault.feature.attachments.SelectableItemState
import com.mahdiwafy.keyvault.feature.attachments.SelectableItemStateRaw
import com.mahdiwafy.keyvault.feature.decorator.ItemDecoratorDate
import com.mahdiwafy.keyvault.feature.decorator.forEachWithDecorUniqueSectionsOnly
import com.mahdiwafy.keyvault.feature.generator.history.GeneratorHistoryItem
import com.mahdiwafy.keyvault.feature.generator.history.mapLatestScoped
import com.mahdiwafy.keyvault.feature.generator.wordlist.list.WordlistListState
import com.mahdiwafy.keyvault.feature.home.vault.model.VaultItem2
import com.mahdiwafy.keyvault.feature.home.vault.screen.VaultViewRoute
import com.mahdiwafy.keyvault.feature.home.vault.screen.toVaultListItem
import com.mahdiwafy.keyvault.feature.localization.TextHolder
import com.mahdiwafy.keyvault.feature.navigation.NavigationIntent
import com.mahdiwafy.keyvault.feature.navigation.state.RememberStateFlowScope
import com.mahdiwafy.keyvault.feature.navigation.state.produceScreenState
import com.mahdiwafy.keyvault.feature.search.search.mapListShape
import com.mahdiwafy.keyvault.feature.watchtower.DISMISS_NOTIFICATIONS_DELAY_MS
import com.mahdiwafy.keyvault.ui.selection.removeMissingSelection
import com.mahdiwafy.keyvault.ui.selection.selectionHandle
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toImmutableList
import kotlinx.collections.immutable.toPersistentHashSet
import kotlinx.collections.immutable.toPersistentList
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.runningReduce
import kotlinx.coroutines.flow.shareIn
import org.koin.compose.currentKoinScope

private data class AhAh(
    val cipher: DSecret,
    val alert: DWatchtowerAlert,
)

private data class ConfigMapper(
    val concealFields: Boolean,
    val appIcons: Boolean,
    val websiteIcons: Boolean,
)

@Composable
fun produceWatchtowerNewAlertsState(
    args: WatchtowerAlertsRoute.Args,
) = with(currentKoinScope()) {
    produceWatchtowerNewAlertsState(
        filterContext = get(),
        args = args,
        markAllWatchtowerAlertAsRead = get(),
        markWatchtowerAlertsAsRead = get(),
        getProfiles = get(),
        getOrganizations = get(),
        getCiphers = get(),
        getWatchtowerAlerts = get(),
        getTotpCode = get(),
        getConcealFields = get(),
        getAppIcons = get(),
        getWebsiteIcons = get(),
        dateFormatter = get(),
        clipboardService = get(),
        dismissNotificationsByChannel = get(),
    )
}

@Composable
fun produceWatchtowerNewAlertsState(
    filterContext: CipherFilterContext,
    args: WatchtowerAlertsRoute.Args,
    markAllWatchtowerAlertAsRead: MarkAllWatchtowerAlertAsRead,
    markWatchtowerAlertsAsRead: MarkWatchtowerAlertsAsRead,
    getProfiles: GetProfiles,
    getOrganizations: GetOrganizations,
    getCiphers: GetCiphers,
    getWatchtowerAlerts: GetWatchtowerAlerts,
    getTotpCode: GetTotpCode,
    getConcealFields: GetConcealFields,
    getAppIcons: GetAppIcons,
    getWebsiteIcons: GetWebsiteIcons,
    dateFormatter: DateFormatter,
    clipboardService: ClipboardService,
    dismissNotificationsByChannel: DismissNotificationsByChannel,
): Loadable<WatchtowerNewAlertsState> = produceScreenState(
    initial = Loadable.Loading,
    key = "watchtower_new_alerts",
    args = arrayOf(
        dateFormatter,
        clipboardService,
    ),
) {
    watchtowerNewAlertsStateProducer(
        filterContext = filterContext,
        args = args,
        markAllWatchtowerAlertAsRead = markAllWatchtowerAlertAsRead,
        markWatchtowerAlertsAsRead = markWatchtowerAlertsAsRead,
        getProfiles = getProfiles,
        getOrganizations = getOrganizations,
        getCiphers = getCiphers,
        getWatchtowerAlerts = getWatchtowerAlerts,
        getTotpCode = getTotpCode,
        getConcealFields = getConcealFields,
        getAppIcons = getAppIcons,
        getWebsiteIcons = getWebsiteIcons,
        dateFormatter = dateFormatter,
        clipboardService = clipboardService,
        dismissNotificationsByChannel = dismissNotificationsByChannel,
    )
}

suspend fun RememberStateFlowScope.watchtowerNewAlertsStateProducer(
    filterContext: CipherFilterContext,
    args: WatchtowerAlertsRoute.Args,
    markAllWatchtowerAlertAsRead: MarkAllWatchtowerAlertAsRead,
    markWatchtowerAlertsAsRead: MarkWatchtowerAlertsAsRead,
    getProfiles: GetProfiles,
    getOrganizations: GetOrganizations,
    getCiphers: GetCiphers,
    getWatchtowerAlerts: GetWatchtowerAlerts,
    getTotpCode: GetTotpCode,
    getConcealFields: GetConcealFields,
    getAppIcons: GetAppIcons,
    getWebsiteIcons: GetWebsiteIcons,
    dateFormatter: DateFormatter,
    clipboardService: ClipboardService,
    dismissNotificationsByChannel: DismissNotificationsByChannel,
): Flow<Loadable<WatchtowerNewAlertsState>> {
    // Dismiss all the notifications related to
    // the watchtower. You're on the watchtower
    // screen, so you must have seen all the alerts.
    isStartedFlow
        .filter { it }
        .onEach {
            delay(DISMISS_NOTIFICATIONS_DELAY_MS)
            dismissNotificationsByChannel(DNotificationChannel.WATCHTOWER)
                .bind()
        }
        .launchIn(screenScope)

    val copy = copier()

    fun navigatePopAll() {
        val intent = NavigationIntent.PopById(
            WatchtowerAlertsRoute.ROUTER_NAME,
            exclusive = false,
        )
        navigate(intent)
    }

    fun onClick(
        item: AhAh,
    ) {
        val route = VaultViewRoute(
            itemId = item.cipher.id,
            accountId = item.cipher.accountId,
            tag = item.alert.alertId,
        )
        val intent = NavigationIntent.Composite(
            listOf(
                NavigationIntent.PopById(WatchtowerAlertsRoute.ROUTER_NAME),
                NavigationIntent.NavigateToRoute(route),
            ),
        )
        navigate(intent)
    }

    val configFlow = combine(
        getConcealFields(),
        getAppIcons(),
        getWebsiteIcons(),
    ) { concealFields, appIcons, websiteIcons ->
        ConfigMapper(
            concealFields = concealFields,
            appIcons = appIcons,
            websiteIcons = websiteIcons,
        )
    }.distinctUntilChanged()
    val organizationsByIdFlow = getOrganizations()
        .map { organizations ->
            organizations
                .associateBy { it.id }
        }

    val ciphersRawFlow = filterHiddenProfiles(
        getProfiles = getProfiles,
        getCiphers = getCiphers,
        filter = args.filter,
    )
        .map { ciphers -> args.filter.filterCiphers(filterContext, ciphers) }
    val ciphersFlow = ciphersRawFlow
        .map { secrets ->
            secrets
                .filter { secret -> secret.isWatchtowerEligible }
        }
        .shareIn(screenScope, SharingStarted.WhileSubscribed(), replay = 1)

    fun onMarkAllRead() {
        val io = if (args.filter == null) {
            markAllWatchtowerAlertAsRead()
        } else {
            ioEffect {
                // Reuse the exact account/tag/custom-filter scope of this list.
                val ids = ciphersFlow.first()
                    .mapTo(mutableSetOf()) { CipherId(it.id) }
                markWatchtowerAlertsAsRead(ids)
                    .bind()
            }
        }
        io
            .effectTap {
                navigatePopAll()
            }
            .launchIn(appScope)
    }

    val itemSink = mutablePersistedFlow("alert") { "" }
    val selectionHandle = selectionHandle("selection")
    // Automatically remove selection from ciphers
    // that do not exist anymore.
    selectionHandle.removeMissingSelection(
        scope = this,
        itemsFlow = ciphersFlow,
    ) { it.id }

    // TODO: It should be saved in the persistent flow,
    //  so it survives the view model recreation.
    val alertsUnreadMemoFlow = getWatchtowerAlerts()
        .map { alerts ->
            alerts
                .asSequence()
                .filter { !it.read }
                .map { it.alertId }
                .toPersistentHashSet()
        }
        .runningReduce { accumulator, value ->
            accumulator.addAll(value)
        }
        .shareInScreenScope(SharingStarted.Lazily)
    val alertsFlow = getWatchtowerAlerts()
        .combine(alertsUnreadMemoFlow) { alerts, memo ->
            alerts
                .filter { it.alertId in memo }
        }

    data class Data(
        val ciphers: List<DSecret>,
        val alerts: List<DWatchtowerAlert>,
        val organizationsById: Map<String, DOrganization>,
        val config: ConfigMapper,
    )

    val itemsRawFlow = combine(
        ciphersFlow,
        alertsFlow,
        organizationsByIdFlow,
        configFlow,
    ) { ciphers, alerts, organizationsById, config ->
        Data(
            ciphers = ciphers,
            alerts = alerts,
            organizationsById = organizationsById,
            config = config,
        )
    }
        .mapLatestScoped { data ->
            data.alerts
                .mapNotNull { alert ->
                    val cipher = data.ciphers.firstOrNull(alert.cipherId)
                        ?: return@mapNotNull null
                    val el = AhAh(
                        cipher = cipher,
                        alert = alert,
                    )

                    val selectableFlow = selectionHandle
                        .idsFlow
                        .map { ids ->
                            SelectableItemStateRaw(
                                selecting = ids.isNotEmpty(),
                                selected = alert.alertId in ids,
                            )
                        }
                        .distinctUntilChanged()
                        .map { raw ->
                            val toggle = selectionHandle::toggleSelection
                                .partially1(alert.alertId)
                            val onClick = toggle.takeIf { raw.selecting }
                            val onLongClick = toggle
                                .takeIf { !raw.selecting && raw.canSelect }
                            SelectableItemState(
                                selecting = raw.selecting,
                                selected = raw.selected,
                                can = raw.canSelect,
                                onClick = onClick,
                                onLongClick = onLongClick,
                            )
                        }
                    val openedStateFlow = itemSink
                        .map {
                            val isOpened = it == alert.alertId
                            VaultItem2.Item.OpenedState(isOpened)
                        }
                    val sharing = SharingStarted.WhileSubscribed(1000L)
                    val localStateFlow = combine(
                        selectableFlow,
                        openedStateFlow,
                    ) { selectableState, openedState ->
                        VaultItem2.Item.LocalState(
                            openedState,
                            selectableState,
                        )
                    }.persistingStateIn(this, sharing)

                    val id = alert.alertId
                    val item = cipher.toVaultListItem(
                        copy = copy,
                        translator = this@watchtowerNewAlertsStateProducer,
                        getTotpCode = getTotpCode,
                        concealFields = data.config.concealFields,
                        appIcons = data.config.appIcons,
                        websiteIcons = data.config.websiteIcons,
                        organizationsById = emptyMap(),
                        localStateFlow = localStateFlow,
                        onClick = {
                            VaultItem2.Item.Action.Go(
                                onClick = ::onClick
                                    .partially1(el),
                            )
                        },
                        onClickAttachment = {
                            null
                        },
                        onClickPasskey = {
                            null
                        },
                        onClickPassword = {
                            null
                        },
                    ).copy(
                        passkeys = persistentListOf(),
                        attachments2 = persistentListOf(),
                        token = null,
                    )
                    val date = dateFormatter
                        .formatDateTime(alert.reportedAt)
                    WatchtowerNewAlertsState.Item.Alert(
                        id = id,
                        item = item,
                        cipher = cipher,
                        type = alert.type,
                        alert = alert,
                        read = alert.read,
                        date = date,
                    )
                }
        }
    val itemsFlow = itemsRawFlow
        .map { raw ->
            val decorator =
                ItemDecoratorDate<WatchtowerNewAlertsState.Item, WatchtowerNewAlertsState.Item.Alert>(
                    dateFormatter = dateFormatter,
                    selector = { it.alert.reportedAt },
                    factory = { id, text ->
                        WatchtowerNewAlertsState.Item.Section(
                            id = id,
                            text = TextHolder.Value(text),
                        )
                    },
                )
            val out = mutableListOf<WatchtowerNewAlertsState.Item>()
            raw.forEachWithDecorUniqueSectionsOnly(
                decorator = decorator,
                tag = "WatchtowerNewAlerts",
                provideItemId = WatchtowerNewAlertsState.Item::id,
            ) { item ->
                out += item
            }

            val itemsReShaped = out
                .mapListShape()
                .toImmutableList()
            itemsReShaped
        }

    return itemsFlow
        .map { items ->
            val state = WatchtowerNewAlertsState(
                selection = null,
                options = persistentListOf(),
                items = items,
                onMarkAllRead = ::onMarkAllRead,
            )
            Loadable.Ok(state)
        }
}
