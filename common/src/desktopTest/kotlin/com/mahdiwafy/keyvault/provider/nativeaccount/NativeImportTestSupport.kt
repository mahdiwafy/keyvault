package com.mahdiwafy.keyvault.provider.nativeaccount

import app.cash.sqldelight.Query
import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.io.bind
import com.mahdiwafy.keyvault.common.io.io
import com.mahdiwafy.keyvault.common.model.AccountId
import com.mahdiwafy.keyvault.common.model.DSecret
import com.mahdiwafy.keyvault.common.model.FolderHierarchyMode
import com.mahdiwafy.keyvault.common.model.create.CreateRequest
import com.mahdiwafy.keyvault.common.service.imports.ImportAttachmentSink
import com.mahdiwafy.keyvault.common.service.imports.ImportAttachmentSource
import com.mahdiwafy.keyvault.common.service.imports.ImportPlan
import com.mahdiwafy.keyvault.common.service.imports.importSkips
import com.mahdiwafy.keyvault.common.usecase.AddCipher
import com.mahdiwafy.keyvault.common.usecase.AddFolder
import com.mahdiwafy.keyvault.common.usecase.AddFolderRequest
import com.mahdiwafy.keyvault.common.usecase.CommitImportPlanRequest
import com.mahdiwafy.keyvault.common.usecase.GetAccounts
import com.mahdiwafy.keyvault.common.usecase.GetCollections
import com.mahdiwafy.keyvault.common.usecase.ImportCommitStage
import com.mahdiwafy.keyvault.common.usecase.ResolveFolderHierarchyMode
import com.mahdiwafy.keyvault.copy.Base64ServiceJvm
import com.mahdiwafy.keyvault.core.store.bitwarden.BitwardenCipher
import com.mahdiwafy.keyvault.crypto.CryptoGeneratorJvm
import com.mahdiwafy.keyvault.data.Database
import com.mahdiwafy.keyvault.feature.confirmation.organization.FolderInfo
import com.mahdiwafy.keyvault.feature.home.settings.accounts.model.AccountType
import com.mahdiwafy.keyvault.provider.bitwarden.mapper.toDomain
import com.mahdiwafy.keyvault.provider.bitwarden.sync.v2.UploadTestPasswordStrength
import com.mahdiwafy.keyvault.provider.bitwarden.upload.FailingPendingUploadCoordinator
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.CommitImportPlanImpl
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.NativeImportWriterImpl
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.util.ModifyDatabase
import com.mahdiwafy.keyvault.provider.nativeaccount.blob.NativeBlobStore
import com.mahdiwafy.keyvault.provider.nativeaccount.blob.nativeBlobIdOf
import com.mahdiwafy.keyvault.provider.nativeaccount.save.NativeAccountSave
import com.mahdiwafy.keyvault.provider.nativeaccount.sync.SyncDevice
import com.mahdiwafy.keyvault.keyvault.test.createAccount
import com.mahdiwafy.keyvault.util.io.toKotlinxIoPath
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.flowOf
import kotlinx.io.Source
import kotlinx.io.buffered
import kotlinx.io.files.SystemFileSystem
import kotlinx.io.readByteArray
import kotlin.io.encoding.Base64
import kotlin.test.assertIs
import kotlin.test.assertTrue

internal suspend fun withNativeImportTarget(block: suspend (NativeImportTarget) -> Unit) {
    val harness = NativeCommandsHarness()
    try {
        block(NativeImportTarget(harness))
    } finally {
        harness.closeImportTarget()
    }
}

internal suspend fun NativeCommandsHarness.closeImportTarget() {
    try {
        blobs.deleteBlobDirectory(account.accountId)
        blobs.deleteSealingDirectory(account.accountId)
    } finally {
        account.driver.close()
    }
}

/** A real import into an installed native account. Any separate write or upload fails the test. */
internal class NativeImportTarget private constructor(
    val accountId: String,
    val database: Database,
    val blobs: NativeBlobStore,
    modifyDatabase: ModifyDatabase,
    save: NativeAccountSave,
) {
    constructor(
        harness: NativeCommandsHarness,
        save: NativeAccountSave = harness.nativeSave,
        modifyDatabase: ModifyDatabase = harness.modifyDatabase,
    ) : this(harness.account.accountId, harness.account.database, harness.blobs, modifyDatabase, save)

    constructor(device: SyncDevice) : this(
        device.accountId,
        device.database,
        device.blobs,
        testModifyDatabase(device.manager),
        NativeAccountSave(device.manager, testNativeCrypto, device.clock, device.sessions, device.snapshots),
    )

    private val crypto = CryptoGeneratorJvm()
    private val base64 = Base64ServiceJvm()
    val stages = mutableListOf<ImportCommitStage>()
    val failedItems = mutableListOf<Int>()
    private val commit = CommitImportPlanImpl(
        resolveFolderHierarchyMode = object : ResolveFolderHierarchyMode {
            override fun invoke(accountId: AccountId) = io(FolderHierarchyMode.ParentId)
        },
        addCipher = object : AddCipher {
            override fun invoke(requests: Map<String?, CreateRequest>): IO<List<String>> = error("Separate items")
        },
        addFolder = object : AddFolder {
            override fun invoke(requests: Collection<AddFolderRequest>): IO<List<String>> = error("Separate folders")
        },
        cryptoGenerator = crypto,
        pendingUploadCoordinator = FailingPendingUploadCoordinator,
        base64Service = base64,
        getAccounts = object : GetAccounts {
            override fun invoke() = flowOf(listOf(createAccount(accountId, AccountType.NATIVE)))
        },
        getCollections = object : GetCollections {
            override fun invoke() = flowOf(
                database.collectionQueries.getByAccountId(accountId).executeAsList().map { it.data_.toDomain() },
            )
        },
        nativeImportWriter = NativeImportWriterImpl(
            modifyDatabase = modifyDatabase,
            nativeSave = save,
            blobs = blobs,
            cryptoGenerator = crypto,
            base64Service = base64,
            getPasswordStrength = UploadTestPasswordStrength,
            gpgKeyMetadataResolver = null,
        ),
    )

    suspend fun write(
        plan: ImportPlan,
        source: ImportAttachmentSource,
        folder: FolderInfo = FolderInfo.None,
        collectionId: String? = null,
    ) = commit(
        CommitImportPlanRequest(
            plan = plan,
            accountId = AccountId(accountId),
            untitledTitle = "Untitled",
            attachments = source,
            folder = folder,
            collectionId = collectionId,
            onStage = { stages += it },
            onItemFailure = { failedItems += it },
        ),
    ).bind()

    fun items() = database.cipherQueries.getByAccountId(accountId).executeAsList().map { it.data_ }

    suspend fun assertEmpty() {
        assertTrue(items().isEmpty())
        assertTrue(database.folderQueries.getByAccountId(accountId).executeAsList().isEmpty())
        assertTrue(database.nativeBlobQueries.getByAccountId(accountId).executeAsList().isEmpty())
        val dirs = listOf(blobs.blobDirectory(accountId), blobs.sealingDirectory(accountId))
        dirs.forEach { dir ->
            val path = dir.path.toKotlinxIoPath()
            assertTrue(!SystemFileSystem.exists(path) || SystemFileSystem.list(path).isEmpty())
        }
    }

    suspend fun read(attachment: BitwardenCipher.Attachment): ByteArray {
        val file = assertIs<BitwardenCipher.Attachment.Remote>(attachment)
        val key = Base64.decode(checkNotNull(file.keyBase64))
        return try {
            val id = checkNotNull(nativeBlobIdOf(file.url))
            blobs.open(accountId, id, key).buffered().use { it.readByteArray() }
        } finally {
            key.fill(0)
        }
    }
}

/** Runs [block] while a listener of this query throws [failure], as an observer of a committed write can. */
internal inline fun <T> Query<*>.withFailingListener(
    failure: Throwable,
    block: () -> T,
): T {
    val listener = Query.Listener { throw failure }
    addListener(listener)
    return try {
        block()
    } finally {
        removeListener(listener)
    }
}

internal fun nativeFilePlan(vararg refs: String) = ImportPlan(
    source = ImportPlan.Source(),
    folders = listOf(ImportPlan.Folder("work", null, "Work")),
    items = listOf(
        ImportPlan.Item(
            request = CreateRequest(
                title = "Files",
                type = DSecret.Type.SecureNote,
                favorite = false,
                reprompt = false,
                now = TEST_NOW,
            ),
            folderKey = "work",
            attachments = refs.map { ImportPlan.Attachment(it, it, null) },
        ),
    ),
    skips = importSkips(),
)

/** A single-pass source. Deliver files concurrently, returning them in reverse order. */
internal class NativeImportFiles(
    private val afterRead: suspend () -> Unit = {},
    private val open: (String) -> Source,
) : ImportAttachmentSource {
    var requested: Set<String>? = null
        private set

    override suspend fun <T> extract(
        refs: Set<String>,
        sink: ImportAttachmentSink<T>,
    ): Map<String, T> = coroutineScope {
        check(requested == null)
        requested = refs.toSet()
        val files = refs.reversed().map { ref ->
            async(Dispatchers.IO) { ref to open(ref).use { sink.write(ref, it) } }
        }.awaitAll()
        afterRead()
        files.toMap()
    }
}
