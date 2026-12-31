package com.mahdiwafy.keyvault.provider.nativeaccount

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.io.bind
import com.mahdiwafy.keyvault.common.io.io
import com.mahdiwafy.keyvault.common.io.ioEffect
import com.mahdiwafy.keyvault.common.model.AccountId
import com.mahdiwafy.keyvault.common.service.backup.BackupConfigRepositoryImpl
import com.mahdiwafy.keyvault.common.service.database.vault.VaultDatabaseManager
import com.mahdiwafy.keyvault.common.service.keyvalue.impl.JsonKeyValueStore
import com.mahdiwafy.keyvault.common.usecase.GetCanWrite
import com.mahdiwafy.keyvault.common.usecase.GetWriteAccess
import com.mahdiwafy.keyvault.common.usecase.MarkBackupAsDirty
import com.mahdiwafy.keyvault.common.usecase.QueueSyncById
import com.mahdiwafy.keyvault.core.store.bitwarden.BitwardenCipher
import com.mahdiwafy.keyvault.core.store.bitwarden.FileLocation
import com.mahdiwafy.keyvault.core.store.bitwarden.KeePassToken
import com.mahdiwafy.keyvault.feature.nativeaccount.codec.WhatFields
import com.mahdiwafy.keyvault.feature.nativeaccount.model.Id
import com.mahdiwafy.keyvault.provider.bitwarden.sync.v2.UploadTestMarkBackupAsDirty
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.util.ModifyCipherById
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.util.ModifyDatabase
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.util.ModifyFolderById
import com.mahdiwafy.keyvault.provider.keyvault.session.SerializedTestDatabaseManager
import com.mahdiwafy.keyvault.provider.nativeaccount.save.NativeAccountSave
import kotlinx.coroutines.flow.flowOf
import kotlinx.serialization.json.Json
import kotlin.test.assertEquals
import kotlin.time.Clock
import kotlin.time.Duration.Companion.seconds
import kotlin.time.Instant

/** TEST ONLY: writes to [db] as the app's commands do, by a person who may write, and queues no sync. */
internal fun testModifyDatabase(
    db: VaultDatabaseManager,
    onQueueSync: (AccountId) -> Unit = {},
    onMarkBackupAsDirty: suspend () -> Unit = {},
) = ModifyDatabase(
    db = db,
    getCanWrite = object : GetCanWrite {
        override fun invoke() = flowOf(true)
    },
    getWriteAccess = object : GetWriteAccess {
        override fun invoke() = flowOf(true)
    },
    queueSyncById = object : QueueSyncById {
        override fun invoke(accountId: AccountId): IO<Unit> = io(onQueueSync(accountId))
    },
    markBackupAsDirty = object : MarkBackupAsDirty {
        override fun invoke() = ioEffect {
            onMarkBackupAsDirty()
            UploadTestMarkBackupAsDirty().bind()
        }
    },
)

/**
 * TEST ONLY: the app's commands over a native account on a real database, with the vault's
 * lock, the save at the fixture's clock, and what each call signed read back from the stored
 * bytes.
 */
internal class NativeCommandsHarness(
    val account: NativeTestAccount = newTestNativeAccount(),
    val manager: VaultDatabaseManager = SerializedTestDatabaseManager(account.database),
    onBlobDirectory: suspend (namespace: String) -> Unit = {},
) {

    /** The save's clock: the fixture's, moved on by a second for each read. */
    val clock = object : Clock {
        override fun now(): Instant = account.now.also { account.now += 1.seconds }
    }

    val nativeSave = NativeAccountSave(manager, testNativeCrypto, clock)

    /** The blob files of the account, in a temporary directory of the harness. */
    val blobs = testNativeBlobStore(manager, onDirectory = onBlobDirectory)

    val modifyDatabase = testModifyDatabase(manager)

    val modifyCipherById = ModifyCipherById(modifyDatabase, nativeSave)

    val modifyFolderById = ModifyFolderById(modifyDatabase, nativeSave)

    /** Adds [row] to the native account through a save, and gives the row as stored. */
    fun add(row: BitwardenCipher): BitwardenCipher {
        account.add(row)
        return stored(row.cipherId)
    }

    fun stored(cipherId: String): BitwardenCipher = checkNotNull(account.cipher(cipherId)).data_

    /** The ids of the account's entries. */
    fun entryIds(): Set<String> = account.rows(
        "SELECT lower(hex(entryId)) FROM nativeEntry WHERE accountId = ?",
        1,
    ).toSet()

    /**
     * Runs [block], then gives what each entry it made sets, deletes and names, opened from the
     * stored bytes, and checks the rows against a rebuild.
     */
    suspend fun signed(block: suspend () -> Unit): List<WhatFields> {
        val before = entryIds()
        block()
        val made = entryIds() - before
        account.checkAgainstRebuild(account.now)
        return made.map { account.openedWhat(Id.parseHex(it)) }
    }

    /** A KeePass account with the id [accountId] on the same database, and [row] in it. */
    fun addKeePass(
        accountId: String,
        row: BitwardenCipher,
    ): BitwardenCipher {
        val token = KeePassToken(
            id = accountId,
            key = KeePassToken.Key(passwordBase64 = ""),
            database = KeePassToken.Database(
                fileName = "vault.kdbx",
                location = FileLocation.Local(
                    uri = "file:///vault.kdbx",
                    accessToken = null,
                    managedByApp = false,
                    displayName = "vault.kdbx",
                ),
            ),
        )
        account.database.accountQueries.insert(accountId = accountId, data = token)
        val data = row.copy(accountId = accountId)
        account.database.cipherQueries.insert(
            cipherId = data.cipherId,
            accountId = accountId,
            folderId = data.folderId,
            data = data,
            updatedAt = data.revisionDate,
        )
        return data
    }
}

/** TEST ONLY: the parts [this] sets and deletes, an element with an id not in [known] as `‹list›/+`. */
internal fun List<WhatFields>.parts(known: Set<String> = emptySet()): Pair<Set<String>, Set<String>> {
    fun name(path: String): String {
        val id = path.substringAfterLast('/')
        val list = path.substringBeforeLast('/')
        val isElement = list in LISTS && id !in known
        return if (isElement) "$list/+" else path
    }
    val set = flatMap { it.setPaths }.mapTo(mutableSetOf(), ::name)
    val deleted = flatMap { it.deleted }.mapTo(mutableSetOf(), ::name)
    return set to deleted
}

/** TEST ONLY: [this] signed exactly [set] and [deleted]. */
internal fun List<WhatFields>.assertParts(
    set: Set<String>,
    deleted: Set<String> = emptySet(),
    known: Set<String> = emptySet(),
) {
    assertEquals(set to deleted, parts(known), "The parts signed.")
}

private val LISTS = setOf(
    "/fields",
    "/tags",
    "/links",
    "/attachments",
    "/passwordHistory",
    "/copies",
    "/login/uris",
    "/login/fido2Credentials",
)

/** Backups that are not set up. */
internal fun noBackups() = BackupConfigRepositoryImpl(JsonKeyValueStore(), Json)
