package com.mahdiwafy.keyvault.feature.home.settings.accounts

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.AnnotatedString
import arrow.core.partially1
import com.mahdiwafy.keyvault.common.io.launchIn
import com.mahdiwafy.keyvault.common.model.AccountId
import com.mahdiwafy.keyvault.common.model.AccountTask
import com.mahdiwafy.keyvault.common.model.DAccount
import com.mahdiwafy.keyvault.common.model.DProfile
import com.mahdiwafy.keyvault.common.model.displayName
import com.mahdiwafy.keyvault.common.model.firstOrNull
import com.mahdiwafy.keyvault.common.usecase.GetAccountHasError
import com.mahdiwafy.keyvault.common.usecase.GetAccounts
import com.mahdiwafy.keyvault.common.usecase.GetCanAddAccount
import com.mahdiwafy.keyvault.common.usecase.GetProfiles
import com.mahdiwafy.keyvault.common.usecase.QueueSyncById
import com.mahdiwafy.keyvault.common.usecase.RemoveAccountById
import com.mahdiwafy.keyvault.common.usecase.SupervisorRead
import com.mahdiwafy.keyvault.common.usecase.WindowCoroutineScope
import com.mahdiwafy.keyvault.common.util.StringComparatorIgnoreCase
import com.mahdiwafy.keyvault.common.util.flow.foldAsList
import com.mahdiwafy.keyvault.feature.auth.AccountViewRoute
import com.mahdiwafy.keyvault.feature.auth.AccountViewRouteFactory
import com.mahdiwafy.keyvault.feature.confirmation.ConfirmationRouteFactory
import com.mahdiwafy.keyvault.feature.confirmation.createConfirmationDialogIntent
import com.mahdiwafy.keyvault.feature.home.settings.accounts.model.AccountItem
import com.mahdiwafy.keyvault.feature.home.settings.accounts.model.AddAccountOption
import com.mahdiwafy.keyvault.feature.home.settings.accounts.model.addableAccountOptions
import com.mahdiwafy.keyvault.feature.home.settings.accounts.model.groups
import com.mahdiwafy.keyvault.feature.home.vault.VaultRoute
import com.mahdiwafy.keyvault.feature.home.vault.VaultRouteFactory
import com.mahdiwafy.keyvault.feature.home.vault.by
import com.mahdiwafy.keyvault.feature.home.vault.model.VaultItemIcon
import com.mahdiwafy.keyvault.feature.home.vault.model.short
import com.mahdiwafy.keyvault.feature.localization.TextHolder
import com.mahdiwafy.keyvault.feature.localization.wrap
import com.mahdiwafy.keyvault.feature.navigation.NavigationIntent
import com.mahdiwafy.keyvault.feature.navigation.state.RememberStateFlowScope
import com.mahdiwafy.keyvault.feature.navigation.state.onClick
import com.mahdiwafy.keyvault.feature.navigation.state.produceScreenState
import com.mahdiwafy.keyvault.platform.CurrentPlatform
import com.mahdiwafy.keyvault.platform.util.hasWatch
import com.mahdiwafy.keyvault.res.*
import com.mahdiwafy.keyvault.res.Res
import com.mahdiwafy.keyvault.ui.BetaBadge
import com.mahdiwafy.keyvault.ui.FlatItemAction
import com.mahdiwafy.keyvault.ui.SyncSupervisorImpl
import com.mahdiwafy.keyvault.ui.buildContextItems
import com.mahdiwafy.keyvault.ui.icons.KeyVaultCipher
import com.mahdiwafy.keyvault.common.model.generateAccentColorsByAccountId
import com.mahdiwafy.keyvault.ui.icons.icon
import com.mahdiwafy.keyvault.ui.selection.SelectionItem
import com.mahdiwafy.keyvault.ui.selection.deselect
import com.mahdiwafy.keyvault.ui.selection.selectionHandle
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.DelicateCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.shareIn
import org.koin.compose.currentKoinScope
import com.mahdiwafy.keyvault.ui.theme.toColor

@Composable
fun accountListScreenState(
    rootRouterName: String?,
): AccountListStateWrapper = with(currentKoinScope()) {
    accountListScreenState(
        rootRouterName = rootRouterName,
        queueSyncById = get(),
        syncSupervisor = get(),
        removeAccountById = get(),
        getAccounts = get(),
        getProfiles = get(),
        getAccountHasError = get(),
        getCanAddAccount = get(),
        vaultRouteFactory = get(),
        accountViewRouteFactory = get(),
        confirmationRouteFactory = get(),
        windowCoroutineScope = get(),
    )
}

@Composable
fun accountListScreenState(
    rootRouterName: String?,
    queueSyncById: QueueSyncById,
    syncSupervisor: SupervisorRead,
    removeAccountById: RemoveAccountById,
    getAccounts: GetAccounts,
    getProfiles: GetProfiles,
    getAccountHasError: GetAccountHasError,
    getCanAddAccount: GetCanAddAccount,
    vaultRouteFactory: VaultRouteFactory,
    accountViewRouteFactory: AccountViewRouteFactory,
    confirmationRouteFactory: ConfirmationRouteFactory,
    windowCoroutineScope: WindowCoroutineScope,
): AccountListStateWrapper = produceScreenState(
    key = "account_list",
    initial = AccountListStateWrapper {
        AccountListState()
    },
    args = arrayOf(
        queueSyncById,
        syncSupervisor,
        removeAccountById,
        getAccounts,
        getCanAddAccount,
    ),
) {
    accountListScreenStateProducer(
        rootRouterName = rootRouterName,
        queueSyncById = queueSyncById,
        syncSupervisor = syncSupervisor,
        removeAccountById = removeAccountById,
        getAccounts = getAccounts,
        getProfiles = getProfiles,
        getAccountHasError = getAccountHasError,
        getCanAddAccount = getCanAddAccount,
        vaultRouteFactory = vaultRouteFactory,
        accountViewRouteFactory = accountViewRouteFactory,
        confirmationRouteFactory = confirmationRouteFactory,
        windowCoroutineScope = windowCoroutineScope,
    )
}

suspend fun RememberStateFlowScope.accountListScreenStateProducer(
    rootRouterName: String?,
    queueSyncById: QueueSyncById,
    syncSupervisor: SupervisorRead,
    removeAccountById: RemoveAccountById,
    getAccounts: GetAccounts,
    getProfiles: GetProfiles,
    getAccountHasError: GetAccountHasError,
    getCanAddAccount: GetCanAddAccount,
    vaultRouteFactory: VaultRouteFactory,
    accountViewRouteFactory: AccountViewRouteFactory,
    confirmationRouteFactory: ConfirmationRouteFactory,
    windowCoroutineScope: WindowCoroutineScope,
): Flow<AccountListStateWrapper> {
    val selectionHandle = selectionHandle("selection")
    val selectedAccountsFlow = getAccounts()
        .combine(selectionHandle.idsFlow) { accounts, selectedAccountIds ->
            selectedAccountIds
                .mapNotNull { selectedAccountId ->
                    val account = accounts
                        .firstOrNull { it.id.id == selectedAccountId }
                        ?: return@mapNotNull null
                    selectedAccountId to account
                }
                .toMap()
        }
        .distinctUntilChanged()
        .shareIn(screenScope, SharingStarted.Lazily, replay = 1)

    val selectionModeFlow = selectionHandle
        .idsFlow
        .map { accountIds -> accountIds.isNotEmpty() }
        .distinctUntilChanged()

    val accountIdsSyncFlow = syncSupervisor
        .get(AccountTask.SYNC)
        .map { accounts ->
            accounts.map { it.id }.toSet()
        }

    /**
     * Returns a binary flow that determines whether the
     * account is being sync-ed at this moment or not.
     */
    fun getIsAccountSyncingFlow(
        accountId: AccountId,
    ) = accountIdsSyncFlow.map { accountId.id in it }

    val accountIdsRemoveSupervisor = SyncSupervisorImpl<String>()

    /**
     * Returns a binary flow that determines whether the
     * account is being removed at this moment or not.
     */
    fun getIsAccountRemovingFlow(
        accountId: AccountId,
    ) = accountIdsRemoveSupervisor.output.map { accountId.id in it }

    fun doSyncAccountById(accountId: AccountId) {
        queueSyncById(accountId).launchIn(windowCoroutineScope)
    }

    suspend fun onDelete(
        accountIds: Set<AccountId>,
    ) {
        val intent = createConfirmationDialogIntent(
            confirmationRouteFactory = confirmationRouteFactory,
            icon = icon(Icons.AutoMirrored.Outlined.Logout),
            title = translate(Res.string.account_log_out_confirmation_title),
            message = translate(Res.string.account_log_out_confirmation_text),
        ) {
            removeAccountById(accountIds)
                .launchIn(windowCoroutineScope)
        }
        navigate(intent)
    }

    fun onSync(
        accountIds: Set<AccountId>,
    ) {
        accountIds.forEach { accountId ->
            doSyncAccountById(accountId)
        }
    }

    val selectionFlow = combine(
        getAccounts()
            .map { accounts ->
                accounts
                    .map { it.id }
                    .toSet()
            }
            .distinctUntilChanged(),
        selectedAccountsFlow,
        getProfiles(),
    ) { accountIds, selectedAccounts, profiles ->
        if (selectedAccounts.isEmpty()) {
            return@combine null
        }

        val selectedAccountIds = selectedAccounts.keys
        val f = selectedAccountIds
            .map { AccountId(it) }
            .toSet()
        val actions = buildContextItems {
            section {
                // An option to view all the items that belong
                // to these folders.
                this += FlatItemAction(
                    id = "accounts.selection.viewItems",
                    leading = icon(Icons.Outlined.KeyVaultCipher),
                    title = Res.string.items.wrap(),
                    onClick = onClick {
                        val accounts = selectedAccounts.values
                        val route = vaultRouteFactory.by(accounts = accounts)
                        val intent = NavigationIntent.NavigateToRoute(route)
                        navigate(intent)
                    },
                )
            }
            section {
                this += FlatItemAction(
                    id = "accounts.selection.logOut",
                    icon = Icons.AutoMirrored.Outlined.Logout,
                    title = Res.string.account_action_log_out_title.wrap(),
                    danger = true,
                    onClick = onClick {
                        onDelete(f)
                    },
                )
            }
        }
        AccountListState.Selection(
            count = selectedAccounts.size,
            actions = actions.toImmutableList(),
            onSelectAll = selectionHandle::setSelection
                .partially1(accountIds.map { it.id }.toSet())
                .takeIf {
                    accountIds.size > f.size
                },
            onSync = ::onSync
                .partially1(accountIds),
            onClear = selectionHandle::clearSelection,
            items = {
                selectedAccounts.values
                    .map { account ->
                        val profile = profiles.firstOrNull(account.id)
                        val accent = profile?.accentColor
                            ?: generateAccentColorsByAccountId(account.id.id)
                        SelectionItem(
                            key = account.id.id,
                            title = profile?.displayName
                                ?: account.username.orEmpty(),
                            text = account.host,
                            icon = profile.accountIcon(),
                            accent = accent,
                        )
                    }
                    .sortedWith(StringComparatorIgnoreCase { it.text })
                    .toImmutableList()
            },
            onDeselect = selectionHandle::deselect,
        )
    }

    fun flowOfItems(
        accounts: List<DAccount>,
        profiles: List<DProfile>,
    ) = accounts
        .map {
            val profile = profiles.firstOrNull(it.id)

            val errorFlow = getAccountHasError(it.id)
            val syncingFlow = getIsAccountSyncingFlow(it.id)
            val removingFlow = getIsAccountRemovingFlow(it.id)
            combine(
                errorFlow,
                syncingFlow,
                removingFlow,
                selectionHandle
                    .idsFlow
                    .map { accountIds ->
                        it.id.id in accountIds
                    },
                selectionModeFlow,
            ) { error, syncing, removing, selected, selectionMode ->
                val busy = syncing || removing
                val accent = profile?.accentColor
                    ?: generateAccentColorsByAccountId(it.id.id)
                val icon = profile.accountIcon()
                val title = profile?.displayName?.let(::AnnotatedString)
                AccountItem.Item(
                    id = it.id.id,
                    icon = icon,
                    name = profile?.name.orEmpty(),
                    title = title,
                    text = it.host,
                    error = error,
                    hidden = profile?.hidden == true,
                    premium = profile?.premium == true,
                    syncing = syncing,
                    selecting = selectionMode,
                    actions = listOf(),
                    actionNeeded = false,
                    accentLight = accent.light.toColor(),
                    accentDark = accent.dark.toColor(),
                    isOpened = false,
                    isSelected = selected,
                    onClick = {
                        if (selectionMode) {
                            selectionHandle.toggleSelection(it.id.id)
                        } else {
                            val route = accountViewRouteFactory.create(it.id)
                            val intent = NavigationIntent.Composite(
                                listOfNotNull(
                                    rootRouterName
                                        ?.let(NavigationIntent::PopById),
                                    NavigationIntent.NavigateToRoute(route),
                                ),
                            )
                            navigate(intent)
                        }
                    },
                    onLongClick = if (selectionMode) {
                        null
                    } else {
                        // lambda
                        selectionHandle::toggleSelection.partially1(it.id.id)
                    },
                )
            }
        }
        .foldAsList()
        .map { items ->
            items
                .sortedWith(StringComparatorIgnoreCase { it.text })
        }

    return combine(
        combine(
            getAccounts(),
            getProfiles(),
        ) { accounts, profiles ->
            flowOfItems(
                accounts = accounts,
                profiles = profiles,
            )
        }
            .flatMapLatest { it }
            .map {
                val list = mutableListOf<AccountItem>()
                if (it.isNotEmpty()) {
                    list += AccountItem.Section(
                        id = "bitwarden",
                        text = "Bitwarden",
                    )
                    list += it
                }
                list
            },
        selectionFlow,
        getCanAddAccount(),
    ) { items, selection, canAddAccount ->
        AccountListStateWrapper { onAddAccount ->
            val addNewAccountOptions = if (canAddAccount && selection == null) {
                buildContextItems {
                    // A separator between KeyVault's own vaults and the other providers.
                    addableAccountOptions().groups().forEach { group ->
                        section {
                            group.forEach { option ->
                                this += FlatItemAction(
                                    id = "accounts.add.${option.name}",
                                    leading = icon(option.icon),
                                    title = option.title,
                                    text = TextHolder.Res(option.descriptionRes),
                                    trailing = if (option.beta) {
                                        // composable
                                        {
                                            BetaBadge()
                                        }
                                    } else null,
                                    onClick = onAddAccount
                                        .partially1(option),
                                )
                            }
                        }
                    }
                }
            } else emptyList()
            AccountListState(
                selection = selection,
                items = items,
                isLoading = false,
                addNewAccountOptions = addNewAccountOptions,
                onAddNewAccount = onAddAccount
                    .partially1(AddAccountOption.BITWARDEN)
                    .takeIf { canAddAccount && selection == null },
            )
        }
    }
}

internal fun DProfile?.accountIcon(): VaultItemIcon {
    val fallback = VaultItemIcon.TextIcon.short(this?.name.orEmpty())
    return this?.accountIcons?.effective?.let { VaultItemIcon.CustomImage(it, fallback) } ?: fallback
}
