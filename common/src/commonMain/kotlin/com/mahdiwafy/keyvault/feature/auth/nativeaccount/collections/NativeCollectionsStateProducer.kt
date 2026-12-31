package com.mahdiwafy.keyvault.feature.auth.nativeaccount.collections

import androidx.compose.runtime.Composable
import com.mahdiwafy.keyvault.common.model.Loadable
import com.mahdiwafy.keyvault.common.service.database.vault.VaultDatabaseManager
import com.mahdiwafy.keyvault.common.usecase.GetCiphers
import com.mahdiwafy.keyvault.common.usecase.GetCollections
import com.mahdiwafy.keyvault.feature.auth.nativeaccount.nativeTokenFlow
import com.mahdiwafy.keyvault.feature.confirmation.ConfirmationRouteFactory
import com.mahdiwafy.keyvault.feature.navigation.state.RememberStateFlowScope
import com.mahdiwafy.keyvault.feature.navigation.state.navigatePopSelf
import com.mahdiwafy.keyvault.feature.navigation.state.produceScreenState
import com.mahdiwafy.keyvault.provider.nativeaccount.host.NativeHostStatements
import com.mahdiwafy.keyvault.provider.nativeaccount.people.NativeAccountPeople
import com.mahdiwafy.keyvault.res.Res
import com.mahdiwafy.keyvault.res.native_collection_only_you
import com.mahdiwafy.keyvault.res.native_collections_none
import com.mahdiwafy.keyvault.res.native_collections_none_shared
import com.mahdiwafy.keyvault.res.native_collections_shared_section_title
import com.mahdiwafy.keyvault.res.native_grant_level_edit
import com.mahdiwafy.keyvault.res.native_grant_level_view
import kotlinx.collections.immutable.toPersistentList
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.transform
import org.jetbrains.compose.resources.StringResource
import org.koin.compose.currentKoinScope

@Composable
internal fun produceNativeCollectionsScreenState(accountId: String): Loadable<NativeCollectionsState> =
    with(currentKoinScope()) {
        produceNativeCollectionsScreenState(
            accountId = accountId,
            db = get(),
            getCollections = get(),
            getCiphers = get(),
            people = get(),
            host = get(),
            confirmationRouteFactory = get(),
        )
    }

@Suppress("LongParameterList") // What the screen reads the collections with, and makes one with.
@Composable
internal fun produceNativeCollectionsScreenState(
    accountId: String,
    db: VaultDatabaseManager,
    getCollections: GetCollections,
    getCiphers: GetCiphers,
    people: NativeAccountPeople,
    host: NativeHostStatements,
    confirmationRouteFactory: ConfirmationRouteFactory,
): Loadable<NativeCollectionsState> = produceScreenState(
    initial = Loadable.Loading,
    key = "native_collections:$accountId",
    args = arrayOf(
        accountId,
        db,
        getCollections,
        getCiphers,
        people,
        host,
        confirmationRouteFactory,
    ),
) {
    nativeCollectionsStateProducer(
        accountId = accountId,
        collections = nativeCollectionsNowFlow(
            accountId = accountId,
            tokenFlow = db.nativeTokenFlow(accountId),
            people = people.peopleNow(accountId),
            collections = getCollections(),
            ciphers = getCiphers(),
        ),
        host = host,
        confirmationRouteFactory = confirmationRouteFactory,
    )
}

/** The full list of the account's [collections]. It closes where the account is gone from this device. */
internal fun RememberStateFlowScope.nativeCollectionsStateProducer(
    accountId: String,
    collections: Flow<NativeCollectionsNow?>,
    host: NativeHostStatements,
    confirmationRouteFactory: ConfirmationRouteFactory,
): Flow<Loadable<NativeCollectionsState>> {
    var closed = false
    return collections
        .filterNotNull()
        .transform { now ->
            if (now.active) {
                val state = NativeCollectionsState(
                    groups = nativeCollectionGroups(accountId, now).toPersistentList(),
                    emptyText = nativeCollectionsNoneText(now)?.let { translate(it) },
                    onCreate = nativeCollectionCreate(accountId, now, host, confirmationRouteFactory),
                )
                emit(Loadable.Ok(state))
            } else if (!closed) {
                closed = true
                navigatePopSelf()
            }
        }
}

private suspend fun RememberStateFlowScope.nativeCollectionGroups(
    accountId: String,
    now: NativeCollectionsNow,
): List<NativeCollectionsState.Group> {
    suspend fun group(
        id: String,
        title: StringResource,
        collections: List<NativeReadCollection>,
    ): NativeCollectionsState.Group? {
        if (collections.isEmpty()) return null
        return NativeCollectionsState.Group(
            id = id,
            title = translate(title),
            rows = collections
                .map { nativeCollectionRow(accountId, it, grouped = true) }
                .toPersistentList(),
        )
    }
    if (now.owner) {
        val (shared, own) = now.collections.partition { it.shared }
        return listOfNotNull(
            group("shared", Res.string.native_collections_shared_section_title, shared),
            group("only_you", Res.string.native_collection_only_you, own),
        )
    }
    val (edit, view) = now.collections.partition { it.ownLevel != NativeCollectionLevel.View }
    return listOfNotNull(
        group("edit", Res.string.native_grant_level_edit, edit),
        group("view", Res.string.native_grant_level_view, view),
    )
}

/** Says that this device's person can read no collection; null where they can. */
internal fun nativeCollectionsNoneText(now: NativeCollectionsNow): StringResource? = when {
    now.collections.isNotEmpty() -> null
    now.owner -> Res.string.native_collections_none
    else -> Res.string.native_collections_none_shared
}
