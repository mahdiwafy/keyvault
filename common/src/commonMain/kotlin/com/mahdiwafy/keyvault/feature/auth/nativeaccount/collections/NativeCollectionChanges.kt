package com.mahdiwafy.keyvault.feature.auth.nativeaccount.collections

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.io.bind
import com.mahdiwafy.keyvault.common.model.DCollection
import com.mahdiwafy.keyvault.common.usecase.RenameCollection
import com.mahdiwafy.keyvault.common.usecase.SyncById
import com.mahdiwafy.keyvault.feature.auth.nativeaccount.NATIVE_SYNC_LIMIT
import com.mahdiwafy.keyvault.feature.auth.nativeaccount.NativeAccountActions
import com.mahdiwafy.keyvault.feature.auth.nativeaccount.NativeAccountChanges
import com.mahdiwafy.keyvault.provider.nativeaccount.host.NativeHostAnswer
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlin.time.Duration

/**
 * What the screen of a collection changes it with: who can read it, its name, and that it is
 * deleted.
 */
internal class NativeCollectionChanges(
    actions: NativeAccountActions,
    collections: Flow<List<DCollection>>,
    val rename: RenameCollection,
    syncById: SyncById,
    syncLimit: Duration = NATIVE_SYNC_LIMIT,
) : NativeAccountChanges(actions, collections, syncById, syncLimit) {
    private val deletingSink = MutableStateFlow(false)

    /** This screen deletes the collection, or has: it knows why it is gone. */
    val deleting: Boolean get() = deletingSink.value

    /** Runs [delete], the command that deletes the collection, as this screen's own. */
    fun deleting(delete: IO<NativeHostAnswer>): IO<NativeHostAnswer> = {
        var signed = false
        // Before the command: the screen may see that the collection is gone before it returns.
        deletingSink.value = true
        try {
            delete.bind().also { signed = it is NativeHostAnswer.Signed }
        } finally {
            deletingSink.value = signed
        }
    }
}
