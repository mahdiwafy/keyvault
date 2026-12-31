package com.mahdiwafy.keyvault.feature.auth.nativeaccount.collections

import com.mahdiwafy.keyvault.feature.auth.nativeaccount.nativeNamesText
import com.mahdiwafy.keyvault.feature.auth.nativeaccount.nativeShownNames
import com.mahdiwafy.keyvault.feature.nativeaccount.model.Id
import com.mahdiwafy.keyvault.feature.navigation.state.RememberStateFlowScope
import com.mahdiwafy.keyvault.provider.nativeaccount.people.NativePeopleNow
import com.mahdiwafy.keyvault.res.Res
import com.mahdiwafy.keyvault.res.error_native_refused_stopped
import com.mahdiwafy.keyvault.res.native_account_too_old
import com.mahdiwafy.keyvault.res.native_collection_save_choose
import com.mahdiwafy.keyvault.res.native_collection_save_none
import com.mahdiwafy.keyvault.res.native_collection_save_syncing
import com.mahdiwafy.keyvault.res.native_collection_save_view_only
import com.mahdiwafy.keyvault.res.native_collections_none_shared
import com.mahdiwafy.keyvault.res.native_people_you
import org.jetbrains.compose.resources.StringResource

/**
 * Why no collection of a shareable native account is chosen to save an item in: what is missing,
 * or that one has to be chosen. The [writable] ones, by id, are those this device can write to.
 * Null until the people are read.
 */
internal fun nativeSaveReason(
    now: NativePeopleNow,
    writable: Map<Id, Boolean>,
): StringResource? {
    val own = now.people.firstOrNull { it.isOwn }
    val device = now.thisDevice
    if (own == null || device == null) return null
    return when {
        device.stopped || !own.active -> Res.string.error_native_refused_stopped

        device.belowMinimum -> Res.string.native_account_too_old

        writable.isEmpty() ->
            if (own.isHost) Res.string.native_collection_save_none else Res.string.native_collections_none_shared

        writable.values.any { it } -> Res.string.native_collection_save_choose

        // The access is there, but its key is not open on this device yet.
        writable.keys
            .mapNotNull { nativeCollectionLevel(it, own) }
            .any { it != NativeCollectionLevel.View } ->
            Res.string.native_collection_save_syncing

        else -> Res.string.native_collection_save_view_only
    }
}

/** Who can read the [collection], by name: "You, Jordan, Robin"; null where nobody else can. */
internal suspend fun RememberStateFlowScope.nativeReaderNames(
    now: NativePeopleNow,
    collection: Id,
): String? {
    val readers = nativeCollectionReaders(collection, now.people)
    if (readers.size <= 1) return null
    val names = nativeShownNames(now.people)
    return nativeNamesText(
        names = readers.map { (person) ->
            if (person.isOwn) translate(Res.string.native_people_you) else names.getValue(person.id)
        },
    )
}
