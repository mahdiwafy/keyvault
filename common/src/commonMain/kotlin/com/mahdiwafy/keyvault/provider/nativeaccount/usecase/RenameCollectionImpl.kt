package com.mahdiwafy.keyvault.provider.nativeaccount.usecase

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.model.AccountId
import com.mahdiwafy.keyvault.common.model.DCollection
import com.mahdiwafy.keyvault.common.usecase.RenameCollection
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.util.ModifyDatabase
import com.mahdiwafy.keyvault.provider.nativeaccount.save.NativeAccountSave
import com.mahdiwafy.keyvault.provider.nativeaccount.save.NativeChange
import com.mahdiwafy.keyvault.provider.nativeaccount.save.NativeRead
import com.mahdiwafy.keyvault.provider.nativeaccount.save.NativeRowKind
import com.mahdiwafy.keyvault.provider.nativeaccount.save.NativeSave
import com.mahdiwafy.keyvault.provider.nativeaccount.save.requireSaved

/** Saves the name as the account's save does, so a guest who can edit the collection renames it too. */
class RenameCollectionImpl(
    private val modifyDatabase: ModifyDatabase,
    private val nativeSave: NativeAccountSave,
) : RenameCollection {
    override fun invoke(
        collection: DCollection,
        name: String,
    ): IO<Unit> = modifyDatabase { database ->
        val save = NativeSave(
            // A name that is also there is not in the way: the new one settles which name counts. The
            // row's revision still hands back a rename whose dialog showed an older name.
            changes = listOf(NativeChange.CollectionName(collection.id, name, shown = true)),
            reads = listOf(NativeRead(NativeRowKind.Collection, collection.id, collection.revision)),
        )
        // A save that is not saved throws, which rolls it back.
        database.transaction {
            nativeSave.inTransaction(database, collection.accountId, save).requireSaved()
        }
        ModifyDatabase.Result.unit(
            changedAccountIds = setOf(AccountId(collection.accountId)),
        )
    }
}
