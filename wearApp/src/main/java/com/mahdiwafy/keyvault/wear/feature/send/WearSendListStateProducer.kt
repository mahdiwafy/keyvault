package com.mahdiwafy.keyvault.wear.feature.send

import androidx.compose.material.icons.outlined.Keyboard
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.Switch
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.Key
import arrow.core.partially1
import com.mahdiwafy.keyvault.AppMode
import com.mahdiwafy.keyvault.common.io.launchIn
import com.mahdiwafy.keyvault.common.io.nullable
import com.mahdiwafy.keyvault.common.io.parallelSearch
import com.mahdiwafy.keyvault.common.model.AccountTask
import com.mahdiwafy.keyvault.common.model.DSend
import com.mahdiwafy.keyvault.common.model.LockReason
import com.mahdiwafy.keyvault.common.model.filterSends
import com.mahdiwafy.keyvault.ui.icons.iconImageVector
import com.mahdiwafy.keyvault.common.model.titleH
import com.mahdiwafy.keyvault.common.service.clipboard.ClipboardService
import com.mahdiwafy.keyvault.common.usecase.ClearVaultSession
import com.mahdiwafy.keyvault.common.usecase.DateFormatter
import com.mahdiwafy.keyvault.common.usecase.GetAccounts
import com.mahdiwafy.keyvault.common.usecase.GetAppIcons
import com.mahdiwafy.keyvault.common.usecase.GetCanWrite
import com.mahdiwafy.keyvault.common.usecase.GetProfiles
import com.mahdiwafy.keyvault.common.usecase.GetSends
import com.mahdiwafy.keyvault.common.usecase.GetWebsiteIcons
import com.mahdiwafy.keyvault.common.usecase.QueueSyncAll
import com.mahdiwafy.keyvault.common.usecase.SendToolbox
import com.mahdiwafy.keyvault.common.usecase.SupervisorRead
import com.mahdiwafy.keyvault.common.usecase.filterHiddenProfiles
import com.mahdiwafy.keyvault.common.util.flow.EventFlow
import com.mahdiwafy.keyvault.common.util.flow.persistingStateIn
import com.mahdiwafy.keyvault.feature.attachments.SelectableItemState
import com.mahdiwafy.keyvault.feature.attachments.SelectableItemStateRaw
import com.mahdiwafy.keyvault.feature.auth.bitwarden.BitwardenLoginRoute
import com.mahdiwafy.keyvault.feature.auth.keepass.KeePassLoginRoute
import com.mahdiwafy.keyvault.feature.decorator.forEachWithDecorUniqueSectionsOnly
import com.mahdiwafy.keyvault.feature.generator.history.mapLatestScoped
import com.mahdiwafy.keyvault.feature.home.settings.accounts.model.AccountType
import com.mahdiwafy.keyvault.feature.home.vault.model.VaultItem2
import com.mahdiwafy.keyvault.feature.home.vault.search.IndexedText
import com.mahdiwafy.keyvault.feature.home.vault.search.find
import com.mahdiwafy.keyvault.feature.home.vault.search.findAlike
import com.mahdiwafy.keyvault.feature.localization.wrap
import com.mahdiwafy.keyvault.feature.navigation.NavigationIntent
import com.mahdiwafy.keyvault.feature.navigation.keyboard.KeyShortcut
import com.mahdiwafy.keyvault.feature.navigation.keyboard.interceptKeyEvents
import com.mahdiwafy.keyvault.feature.navigation.registerRouteResultReceiver
import com.mahdiwafy.keyvault.feature.navigation.state.PersistedStorage
import com.mahdiwafy.keyvault.feature.navigation.state.produceScreenState
import com.mahdiwafy.keyvault.feature.search.search.debounceSearch
import com.mahdiwafy.keyvault.feature.send.ComparatorHolder
import com.mahdiwafy.keyvault.feature.send.ScrollPositionState
import com.mahdiwafy.keyvault.feature.send.SendItem
import com.mahdiwafy.keyvault.feature.send.SendRoute
import com.mahdiwafy.keyvault.feature.send.add.SendAddRoute
import com.mahdiwafy.keyvault.feature.send.createSendListSortDecorator
import com.mahdiwafy.keyvault.feature.send.createSendSortItemsFlow
import com.mahdiwafy.keyvault.feature.send.search.LastDeletedSendSort
import com.mahdiwafy.keyvault.feature.send.search.OurFilterResult
import com.mahdiwafy.keyvault.feature.send.search.SendSort
import com.mahdiwafy.keyvault.feature.send.search.createFilter
import com.mahdiwafy.keyvault.feature.send.search.createFilterItemsFlow
import com.mahdiwafy.keyvault.feature.send.search.filter.FilterSendHolder
import com.mahdiwafy.keyvault.feature.send.toVaultListItem
import com.mahdiwafy.keyvault.feature.send.util.SendUtil
import com.mahdiwafy.keyvault.platform.parcelize.LeParcelable
import com.mahdiwafy.keyvault.platform.parcelize.LeParcelize
import com.mahdiwafy.keyvault.platform.util.isRelease
import com.mahdiwafy.keyvault.res.*
import com.mahdiwafy.keyvault.ui.FlatItemAction
import com.mahdiwafy.keyvault.ui.buildContextItems
import com.mahdiwafy.keyvault.ui.icons.SyncIcon
import com.mahdiwafy.keyvault.ui.icons.icon
import com.mahdiwafy.keyvault.ui.selection.selectionHandle
import kotlin.time.measureTimedValue
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toPersistentList
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.shareIn
import kotlinx.coroutines.flow.stateIn
import kotlinx.serialization.Serializable
import org.koin.compose.currentKoinScope

@Composable
fun wearSendListScreenState(
    args: SendRoute.Args,
): WearSendListState = with(currentKoinScope()) {
    wearSendListScreenState(
        args = args,
        getAccounts = get(),
        getSends = get(),
        getProfiles = get(),
        getAppIcons = get(),
        getWebsiteIcons = get(),
        dateFormatter = get(),
        clipboardService = get(),
    )
}

@Composable
fun wearSendListScreenState(
    args: SendRoute.Args,
    getAccounts: GetAccounts,
    getSends: GetSends,
    getProfiles: GetProfiles,
    getAppIcons: GetAppIcons,
    getWebsiteIcons: GetWebsiteIcons,
    dateFormatter: DateFormatter,
    clipboardService: ClipboardService,
): WearSendListState = produceScreenState(
    key = "send_list",
    initial = WearSendListState(),
    args = arrayOf(
        getAccounts,
        dateFormatter,
        clipboardService,
    ),
) {
    val copy = copier()
    val ciphersRawFlow = filterHiddenProfiles(
        getProfiles = getProfiles,
        getSends = getSends,
        filter = null,
    )

    val cipherSink = EventFlow<DSend>()

    val itemSink = mutablePersistedFlow("lole") { "" }

    val sortDefault = ComparatorHolder(
        comparator = LastDeletedSendSort,
        reversed = true,
    )
    val sortSink = mutablePersistedFlow(
        key = "sort",
        serialize = { json, value ->
            value.toMap()
        },
        deserialize = { json, value ->
            ComparatorHolder.of(value)
        },
    ) {
        val sort = args.sort
        if (sort != null) {
            ComparatorHolder(
                comparator = sort,
            )
        } else {
            sortDefault
        }
    }

    var scrollPositionKey: Any? = null
    val scrollPositionSink = mutablePersistedFlow<ScrollPositionState>("scroll_state") { ScrollPositionState() }

    val filterResult = createFilter()

    data class ConfigMapper(
        val appIcons: Boolean,
        val websiteIcons: Boolean,
    )

    val configFlow = combine(
        getAppIcons(),
        getWebsiteIcons(),
    ) { appIcons, websiteIcons ->
        ConfigMapper(
            appIcons = appIcons,
            websiteIcons = websiteIcons,
        )
    }.distinctUntilChanged()
    val ciphersFlow = combine(
        ciphersRawFlow,
        configFlow,
    ) { secrets, cfg -> secrets to cfg }
        .mapLatestScoped { (secrets, cfg) ->
            val items = secrets
                .map { secret ->
                    val selectableFlow = flowOf(
                        SelectableItemState(
                            selecting = false,
                            selected = false,
                            can = true, // clickable
                            onClick = null,
                            onLongClick = null,
                        ),
                    )
                    val openedStateFlow = itemSink
                        .map {
                            val isOpened = it == secret.id
                            SendItem.Item.OpenedState(isOpened)
                        }
                    val sharing = SharingStarted.WhileSubscribed(1000L)
                    val localStateFlow = combine(
                        selectableFlow,
                        openedStateFlow,
                    ) { selectableState, openedState ->
                        SendItem.Item.LocalState(
                            openedState,
                            selectableState,
                        )
                    }.persistingStateIn(this, sharing)
                    val item = secret.toVaultListItem(
                        copy = copy,
                        appIcons = cfg.appIcons,
                        websiteIcons = cfg.websiteIcons,
                        localStateFlow = localStateFlow,
                        dateFormatter = dateFormatter,
                        onClick = { actions ->
                            SendItem.Item.Action.Go(
                                onClick = cipherSink::emit.partially1(secret),
                            )
                        },
                    )
                    item
                }
                .run { args.filter.filterSends(this) { it.source } }
            items
        }
        .flowOn(Dispatchers.Default)
        .shareIn(this, SharingStarted.WhileSubscribed(5000L), replay = 1)

    val comparatorsListFlow = createSendSortItemsFlow(sortSink)

    data class Rev<T>(
        val count: Int,
        val list: List<T>,
        val revision: Int = 0,
    )

    val ciphersFilteredFlow = createFilteredSendsFlow(
        ciphersFlow = ciphersFlow,
        orderFlow = sortSink,
        filterFlow = filterResult.filterFlow,
        dateFormatter = dateFormatter,
    )
        .map {
            Rev(
                count = it.count,
                list = it.list,
                revision = (it.filterConfig?.id ?: 0) xor
                        (it.orderConfig?.hashCode() ?: 0),
            )
        }
        .flowOn(Dispatchers.Default)
        .shareIn(this, SharingStarted.WhileSubscribed(), replay = 1)

    val filterListFlow = createFilterItemsFlow(
        outputGetter = { it.source },
        outputFlow = ciphersFilteredFlow
            .map { state ->
                state.list.mapNotNull { it as? SendItem.Item }
            },
        profileFlow = getProfiles(),
        cipherGetter = {
            it.source
        },
        cipherFlow = ciphersFlow,
        input = filterResult,
    )
        .stateIn(this, SharingStarted.WhileSubscribed(), OurFilterResult())

    suspend fun createTypeAction(
        type: DSend.Type,
    ) = FlatItemAction(
        leading = icon(type.iconImageVector()),
        title = type.titleH().wrap(),
        onClick = {
            val route = SendAddRoute(
                args = SendAddRoute.Args(
                    type = type,
                ),
            )
            val intent = NavigationIntent.NavigateToRoute(route)
            navigate(intent)
        },
    )

    val itemsFlow = ciphersFilteredFlow
        .map { ciphers ->
            val items = ciphers.list

            @Suppress("UnnecessaryVariable")
            val localScrollPositionKey = items
            scrollPositionKey = localScrollPositionKey

            val lastScrollState = scrollPositionSink.value
            val (firstVisibleItemIndex, firstVisibleItemScrollOffset) =
                if (lastScrollState.revision == ciphers.revision) {
                    val index = items
                        .indexOfFirst { it.id == lastScrollState.id }
                        .takeIf { it >= 0 }
                    index?.let { it to lastScrollState.offset }
                } else {
                    null
                }
                // otherwise start with a first item
                    ?: (0 to 0)

            val a = object : WearSendListState.Content.Items.Revision.Mutable<Pair<Int, Int>> {
                override val value: Pair<Int, Int>
                    get() {
                        val lastScrollState = scrollPositionSink.value
                        val v = if (lastScrollState.revision == ciphers.revision) {
                            val index = items
                                .indexOfFirst { it.id == lastScrollState.id }
                                .takeIf { it >= 0 }
                            index?.let { it to lastScrollState.offset }
                        } else {
                            null
                        } ?: (firstVisibleItemIndex to firstVisibleItemScrollOffset)
                        return v
                    }
            }
            val b = object : WearSendListState.Content.Items.Revision.Mutable<Int> {
                override val value: Int
                    get() = a.value.first
            }
            val c = object : WearSendListState.Content.Items.Revision.Mutable<Int> {
                override val value: Int
                    get() = a.value.second
            }
            WearSendListState.Content.Items(
                onSelected = { key ->
                    itemSink.value = key.orEmpty()
                },
                revision = WearSendListState.Content.Items.Revision(
                    id = ciphers.revision,
                    firstVisibleItemIndex = b,
                    firstVisibleItemScrollOffset = c,
                    onScroll = { index, offset ->
                        if (localScrollPositionKey !== scrollPositionKey) {
                            return@Revision
                        }

                        val item = items.getOrNull(index)
                            ?: return@Revision
                        scrollPositionSink.value = ScrollPositionState(
                            id = item.id,
                            offset = offset,
                            revision = ciphers.revision,
                        )
                    },
                ),
                list = items.toPersistentList(),
                count = ciphers.count,
            )
        }

    val itemsNullableFlow = itemsFlow
        // First search might take some time, but we want to provide
        // initial state as fast as we can.
        .nullable()
        .persistingStateIn(this, SharingStarted.WhileSubscribed(), null)
    combine(
        itemsNullableFlow,
        filterListFlow,
        comparatorsListFlow
            .combine(sortSink) { a, b -> a to b },
    ) { itemsContent, filters, (comparators, sort) ->
        val revision = filters.rev xor sort.hashCode()
        val content = itemsContent
            ?: WearSendListState.Content.Skeleton

        WearSendListState(
            revision = revision,
            filters = filters.items.toPersistentList(),
            sort = comparators.toPersistentList(),
            saveFilters = null,
            clearFilters = filters.onClear,
            clearSort = if (sortDefault != sort) {
                {
                    sortSink.value = sortDefault
                }
            } else {
                null
            },
            content = content,
            sideEffects = WearSendListState.SideEffects(cipherSink),
        )
    }
}

private data class FilteredList<T>(
    val count: Int,
    val list: List<T>,
    val orderConfig: ComparatorHolder? = null,
    val filterConfig: FilterSendHolder? = null,
)

private fun createFilteredSendsFlow(
    ciphersFlow: Flow<List<SendItem.Item>>,
    orderFlow: Flow<ComparatorHolder>,
    filterFlow: Flow<FilterSendHolder>,
    dateFormatter: DateFormatter,
) = ciphersFlow
    .map { items ->
        FilteredList(
            count = items.size,
            list = items,
        )
    }
    .combine(
        flow = orderFlow
            .map { orderConfig ->
                val orderComparator = Comparator<SendItem.Item> { aModel, bModel ->
                    var r = 0
                    if (r == 0) {
                        r = orderConfig.comparator.compare(aModel, bModel)
                        r = if (orderConfig.reversed) -r else r
                    }
                    if (r == 0) {
                        r = aModel.id.compareTo(bModel.id)
                        r = if (orderConfig.reversed) -r else r
                    }
                    r
                }
                orderConfig to orderComparator
            },
    ) { state, (orderConfig, orderComparator) ->
        val sortedAllItems = state.list.sortedWith(orderComparator)
        state.copy(
            list = sortedAllItems,
            orderConfig = orderConfig,
        )
    }
    .combine(
        flow = filterFlow,
    ) { state, filterConfig ->
        state.copy(
            list = filterConfig.activeFilter.filterSends(state.list) { it.source },
            filterConfig = filterConfig,
        )
    }
    .map { state ->
        val orderConfig = state.orderConfig
        val decorator = createSendListSortDecorator(
            orderConfig = orderConfig,
            itemCount = state.list.size,
            dateFormatter = dateFormatter,
        )

        val out = mutableListOf<SendItem>()
        state.list.forEachWithDecorUniqueSectionsOnly(
            decorator = decorator,
            tag = "SendList",
            provideItemId = SendItem::id,
        ) { item ->
            out += item
        }
        FilteredList(
            count = state.list.size,
            list = out.ifEmpty {
                listOf(SendItem.NoItems)
            },
            orderConfig = state.orderConfig,
            filterConfig = state.filterConfig,
        )
    }
