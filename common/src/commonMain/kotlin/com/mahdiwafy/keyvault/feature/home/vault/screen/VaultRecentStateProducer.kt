package com.mahdiwafy.keyvault.feature.home.vault.screen

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import arrow.core.partially1
import com.mahdiwafy.keyvault.common.model.CipherOpenedHistoryMode
import com.mahdiwafy.keyvault.common.model.DOrganization
import com.mahdiwafy.keyvault.common.model.DSecret
import com.mahdiwafy.keyvault.common.model.Loadable
import com.mahdiwafy.keyvault.common.model.getShapeState
import com.mahdiwafy.keyvault.common.service.clipboard.ClipboardService
import com.mahdiwafy.keyvault.common.usecase.CipherToolbox
import com.mahdiwafy.keyvault.common.usecase.ClearVaultSession
import com.mahdiwafy.keyvault.common.usecase.CopyText
import com.mahdiwafy.keyvault.common.usecase.DateFormatter
import com.mahdiwafy.keyvault.common.usecase.GetAccounts
import com.mahdiwafy.keyvault.common.usecase.GetAppIcons
import com.mahdiwafy.keyvault.common.usecase.GetCanWrite
import com.mahdiwafy.keyvault.common.usecase.GetCipherOpenedHistory
import com.mahdiwafy.keyvault.common.usecase.GetCiphers
import com.mahdiwafy.keyvault.common.usecase.GetCollections
import com.mahdiwafy.keyvault.common.usecase.GetConcealFields
import com.mahdiwafy.keyvault.common.usecase.GetFolders
import com.mahdiwafy.keyvault.common.usecase.GetOrganizations
import com.mahdiwafy.keyvault.common.usecase.GetPasswordStrength
import com.mahdiwafy.keyvault.common.usecase.GetProfiles
import com.mahdiwafy.keyvault.common.usecase.GetTotpCode
import com.mahdiwafy.keyvault.common.usecase.GetWebsiteIcons
import com.mahdiwafy.keyvault.common.usecase.QueueSyncAll
import com.mahdiwafy.keyvault.common.usecase.SupervisorRead
import com.mahdiwafy.keyvault.common.usecase.filterHiddenProfiles
import com.mahdiwafy.keyvault.common.util.flow.EventFlow
import com.mahdiwafy.keyvault.feature.attachments.SelectableItemState
import com.mahdiwafy.keyvault.feature.home.vault.model.VaultItem2
import com.mahdiwafy.keyvault.feature.navigation.state.PersistedStorage
import com.mahdiwafy.keyvault.feature.navigation.state.RememberStateFlowScope
import com.mahdiwafy.keyvault.feature.navigation.state.produceScreenState
import com.mahdiwafy.keyvault.ui.tabs.CallsTabs
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import org.koin.compose.currentKoinScope

private data class ConfigMapper(
    val concealFields: Boolean,
    val appIcons: Boolean,
    val websiteIcons: Boolean,
)

@Composable
fun vaultRecentScreenState(
    highlightBackgroundColor: Color,
    highlightContentColor: Color,
) = with(currentKoinScope()) {
    vaultRecentScreenState(
        highlightBackgroundColor = highlightBackgroundColor,
        highlightContentColor = highlightContentColor,
        clearVaultSession = get(),
        getAccounts = get(),
        getCanWrite = get(),
        getCiphers = get(),
        getProfiles = get(),
        getFolders = get(),
        getCollections = get(),
        getOrganizations = get(),
        getTotpCode = get(),
        getConcealFields = get(),
        getAppIcons = get(),
        getWebsiteIcons = get(),
        getPasswordStrength = get(),
        getCipherOpenedHistory = get(),
        toolbox = get(),
        queueSyncAll = get(),
        syncSupervisor = get(),
        dateFormatter = get(),
        clipboardService = get(),
    )
}

@Composable
fun vaultRecentScreenState(
    highlightBackgroundColor: Color,
    highlightContentColor: Color,
    getAccounts: GetAccounts,
    getCanWrite: GetCanWrite,
    getCiphers: GetCiphers,
    getProfiles: GetProfiles,
    getFolders: GetFolders,
    getCollections: GetCollections,
    getOrganizations: GetOrganizations,
    getTotpCode: GetTotpCode,
    getConcealFields: GetConcealFields,
    getAppIcons: GetAppIcons,
    getWebsiteIcons: GetWebsiteIcons,
    getPasswordStrength: GetPasswordStrength,
    getCipherOpenedHistory: GetCipherOpenedHistory,
    clearVaultSession: ClearVaultSession,
    toolbox: CipherToolbox,
    queueSyncAll: QueueSyncAll,
    syncSupervisor: SupervisorRead,
    dateFormatter: DateFormatter,
    clipboardService: ClipboardService,
): Loadable<VaultRecentState> = produceScreenState(
    key = "vault_recent",
    initial = Loadable.Loading,
    args = arrayOf(
        getAccounts,
        getCiphers,
        getTotpCode,
        dateFormatter,
        clipboardService,
    ),
) {
    vaultRecentScreenStateProducer(
        highlightBackgroundColor = highlightBackgroundColor,
        highlightContentColor = highlightContentColor,
        getAccounts = getAccounts,
        getCanWrite = getCanWrite,
        getCiphers = getCiphers,
        getProfiles = getProfiles,
        getFolders = getFolders,
        getCollections = getCollections,
        getOrganizations = getOrganizations,
        getTotpCode = getTotpCode,
        getConcealFields = getConcealFields,
        getAppIcons = getAppIcons,
        getWebsiteIcons = getWebsiteIcons,
        getPasswordStrength = getPasswordStrength,
        getCipherOpenedHistory = getCipherOpenedHistory,
        clearVaultSession = clearVaultSession,
        toolbox = toolbox,
        queueSyncAll = queueSyncAll,
        syncSupervisor = syncSupervisor,
        dateFormatter = dateFormatter,
        clipboardService = clipboardService,
    )
}

suspend fun RememberStateFlowScope.vaultRecentScreenStateProducer(
    highlightBackgroundColor: Color,
    highlightContentColor: Color,
    getAccounts: GetAccounts,
    getCanWrite: GetCanWrite,
    getCiphers: GetCiphers,
    getProfiles: GetProfiles,
    getFolders: GetFolders,
    getCollections: GetCollections,
    getOrganizations: GetOrganizations,
    getTotpCode: GetTotpCode,
    getConcealFields: GetConcealFields,
    getAppIcons: GetAppIcons,
    getWebsiteIcons: GetWebsiteIcons,
    getPasswordStrength: GetPasswordStrength,
    getCipherOpenedHistory: GetCipherOpenedHistory,
    clearVaultSession: ClearVaultSession,
    toolbox: CipherToolbox,
    queueSyncAll: QueueSyncAll,
    syncSupervisor: SupervisorRead,
    dateFormatter: DateFormatter,
    clipboardService: ClipboardService,
): Flow<Loadable<VaultRecentState>> {
    val storage = kotlin.run {
        val disk = loadDiskHandle("vault.recent")
        PersistedStorage.InDisk(disk)
    }

    val tabSink = mutablePersistedFlow(
        key = "tab",
        storage = storage,
    ) {
        CallsTabs.default.name
    }
    val tabFlow = tabSink
        .map {
            kotlin.runCatching {
                CallsTabs.valueOf(it)
            }.getOrNull() ?: CallsTabs.default
        }
        .stateIn(screenScope)

    val copy = copier()

    val cipherSink = EventFlow<DSecret>()

    val recent = createRecentItemsFlow(
        tabFlow = tabFlow,
        copy = copy,
        cipherSink = cipherSink,
        getCiphers = getCiphers,
        getProfiles = getProfiles,
        getOrganizations = getOrganizations,
        getTotpCode = getTotpCode,
        getConcealFields = getConcealFields,
        getAppIcons = getAppIcons,
        getWebsiteIcons = getWebsiteIcons,
        getCipherOpenedHistory = getCipherOpenedHistory,
    )

    val defaultState = VaultRecentState(
        recent = recent
            .stateIn(screenScope),
        selectedTab = tabFlow,
        onSelectTab = { tab ->
            tabSink.value = tab.name
        },
        sideEffects = VaultRecentState.SideEffects(
            selectCipherFlow = cipherSink,
        ),
    )
    return flowOf(Loadable.Ok(defaultState))
}

private fun RememberStateFlowScope.createRecentItemsFlow(
    tabFlow: Flow<CallsTabs>,
    copy: CopyText,
    cipherSink: EventFlow<DSecret>,
    getCiphers: GetCiphers,
    getProfiles: GetProfiles,
    getOrganizations: GetOrganizations,
    getTotpCode: GetTotpCode,
    getConcealFields: GetConcealFields,
    getAppIcons: GetAppIcons,
    getWebsiteIcons: GetWebsiteIcons,
    getCipherOpenedHistory: GetCipherOpenedHistory,
): Flow<List<VaultItem2.Item>> {
    val recentState = MutableStateFlow(
        VaultItem2.Item.LocalState(
            openedState = VaultItem2.Item.OpenedState(false),
            selectableItemState = SelectableItemState(
                selected = false,
                selecting = false,
                can = true,
                onClick = null,
                onLongClick = null,
            ),
        ),
    )

    val ciphersRawFlow = filterHiddenProfiles(
        getProfiles = getProfiles,
        getCiphers = getCiphers,
        filter = null,
    )
    val configFlow = createConfigFlow(
        getConcealFields = getConcealFields,
        getAppIcons = getAppIcons,
        getWebsiteIcons = getWebsiteIcons,
    )
    val organizationsByIdFlow = getOrganizations()
        .map { organizations ->
            organizations
                .associateBy { it.id }
        }
    val recentFLow = createRecentCiphersFlow(
        tabFlow = tabFlow,
        ciphersRawFlow = ciphersRawFlow,
        getCipherOpenedHistory = getCipherOpenedHistory,
    )

    return combine(
        recentFLow,
        organizationsByIdFlow,
        configFlow,
    ) { secrets, organizationsById, cfg -> Triple(secrets, organizationsById, cfg) }
        .map { (secrets, organizationsById, cfg) ->
            createRecentItems(
                secrets = secrets,
                organizationsById = organizationsById,
                cfg = cfg,
                copy = copy,
                getTotpCode = getTotpCode,
                localStateFlow = recentState,
                cipherSink = cipherSink,
            )
        }
}

private fun createConfigFlow(
    getConcealFields: GetConcealFields,
    getAppIcons: GetAppIcons,
    getWebsiteIcons: GetWebsiteIcons,
): Flow<ConfigMapper> = combine(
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

private fun createRecentCiphersFlow(
    tabFlow: Flow<CallsTabs>,
    ciphersRawFlow: Flow<List<DSecret>>,
    getCipherOpenedHistory: GetCipherOpenedHistory,
): Flow<List<DSecret>> = tabFlow
    .flatMapLatest { tab ->
        val mode = when (tab) {
            CallsTabs.RECENTS -> CipherOpenedHistoryMode.Recent
            CallsTabs.FAVORITES -> CipherOpenedHistoryMode.Popular
        }
        getCipherOpenedHistory(mode)
    }
    .map { items ->
        items
            .asSequence()
            .map { it.cipherId }
            .toSet()
    }
    .combine(ciphersRawFlow) { recents, ciphers ->
        recents
            .mapNotNull { recentId ->
                ciphers
                    .firstOrNull { it.id == recentId }
            }
    }

private suspend fun RememberStateFlowScope.createRecentItems(
    secrets: List<DSecret>,
    organizationsById: Map<String, DOrganization>,
    cfg: ConfigMapper,
    copy: CopyText,
    getTotpCode: GetTotpCode,
    localStateFlow: StateFlow<VaultItem2.Item.LocalState>,
    cipherSink: EventFlow<DSecret>,
): List<VaultItem2.Item> {
    val items = secrets
        .map { secret ->
            secret.toVaultListItem(
                copy = copy,
                translator = this@createRecentItems,
                getTotpCode = getTotpCode,
                concealFields = cfg.concealFields,
                appIcons = cfg.appIcons,
                websiteIcons = cfg.websiteIcons,
                organizationsById = organizationsById,
                localStateFlow = localStateFlow,
                onClick = { actions ->
                    VaultItem2.Item.Action.Go(
                        onClick = cipherSink::emit.partially1(secret),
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
            )
        }
    return items
        .mapIndexed { index, item ->
            val shapeState = getShapeState(
                list = items,
                index = index,
                predicate = { el, offset ->
                    true
                },
            )
            item.copy(
                shapeState = shapeState,
            )
        }
}
