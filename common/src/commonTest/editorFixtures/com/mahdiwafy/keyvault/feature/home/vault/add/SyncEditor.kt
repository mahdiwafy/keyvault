package com.mahdiwafy.keyvault.feature.home.vault.add

import com.mahdiwafy.keyvault.common.io.bind
import com.mahdiwafy.keyvault.common.io.io
import com.mahdiwafy.keyvault.common.model.AccountId
import com.mahdiwafy.keyvault.common.model.DSecret
import com.mahdiwafy.keyvault.common.model.FolderHierarchyMode
import com.mahdiwafy.keyvault.common.model.create.CreateRequest
import com.mahdiwafy.keyvault.common.model.create.DeletedItem
import com.mahdiwafy.keyvault.common.model.create.VaultVersion
import com.mahdiwafy.keyvault.common.service.backup.BackupStatus
import com.mahdiwafy.keyvault.common.service.crypto.CryptoGenerator
import com.mahdiwafy.keyvault.common.service.database.vault.VaultDatabaseManager
import com.mahdiwafy.keyvault.common.service.editor.DraftTarget
import com.mahdiwafy.keyvault.common.service.editor.EditorDraftStore
import com.mahdiwafy.keyvault.common.service.file.FileServiceImpl
import com.mahdiwafy.keyvault.common.service.logging.LogRepositoryBridge
import com.mahdiwafy.keyvault.common.service.text.Base64Service
import com.mahdiwafy.keyvault.common.usecase.AddFolder
import com.mahdiwafy.keyvault.common.usecase.AddFolderRequest
import com.mahdiwafy.keyvault.common.usecase.GetCanWrite
import com.mahdiwafy.keyvault.common.usecase.GetPasswordStrength
import com.mahdiwafy.keyvault.common.usecase.GetWriteAccess
import com.mahdiwafy.keyvault.common.usecase.MarkBackupAsDirty
import com.mahdiwafy.keyvault.common.usecase.QueueSyncById
import com.mahdiwafy.keyvault.common.usecase.ResolveFolderHierarchyMode
import com.mahdiwafy.keyvault.common.usecase.WindowCoroutineScope
import com.mahdiwafy.keyvault.feature.auth.common.textFieldHandle
import com.mahdiwafy.keyvault.feature.confirmation.organization.FolderInfo
import com.mahdiwafy.keyvault.feature.editor.EditorController
import com.mahdiwafy.keyvault.feature.editor.openEditorDraft
import com.mahdiwafy.keyvault.presentation.editor.ConflictChoice
import com.mahdiwafy.keyvault.provider.bitwarden.upload.FailingEncryptedFilePendingUploadService
import com.mahdiwafy.keyvault.provider.bitwarden.upload.PendingUploadDirProvider
import com.mahdiwafy.keyvault.provider.bitwarden.upload.PendingUploadScope
import com.mahdiwafy.keyvault.provider.bitwarden.upload.impl.PendingUploadCoordinatorImpl
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.AddCipherImpl
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.GetCipherSnapshotsImpl
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.GetCiphersImpl
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.util.ModifyDatabase
import com.mahdiwafy.keyvault.provider.nativeaccount.blob.NativeBlobStore
import com.mahdiwafy.keyvault.provider.nativeaccount.crypto.NativeAccountCryptoImpl
import com.mahdiwafy.keyvault.provider.nativeaccount.save.NativeAccountSave
import kotlinx.collections.immutable.toPersistentList
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.job
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue
import kotlin.time.Clock
import kotlin.time.Duration.Companion.seconds

internal suspend fun withEditorWindow(test: suspend (WindowCoroutineScope) -> Unit) =
    withContext(Dispatchers.Main.immediate) {
        val job = Job(coroutineContext.job)
        val window = object : WindowCoroutineScope, CoroutineScope by CoroutineScope(coroutineContext + job) {}
        try {
            withTimeout(30.seconds) { test(window) }
        } finally {
            job.cancelAndJoin()
        }
    }

/** One open editor over a real synced database. The test explicitly schedules each sync. */
internal suspend fun withSyncEditor(
    db: VaultDatabaseManager,
    crypto: CryptoGenerator,
    base64: Base64Service,
    strength: GetPasswordStrength,
    test: suspend SyncEditor.() -> Unit,
) = withEditorWindow { window ->
    val snapshots = GetCipherSnapshotsImpl(LogRepositoryBridge(emptyList()), db, strength, window, Dispatchers.Default)
    val ciphers = GetCiphersImpl(snapshots, window)
    val item = ciphers().first().single()
    val screen = AddStateTestScope(window)
    val kind = "${item.type.name}:${item.organizationId.orEmpty()}:${item.reprompt}"
    val target = DraftTarget(item.accountId, kind, cipherId = item.id)
    val draft = assertNotNull(screen.openEditorDraft(EditorDraftStore(db), target))
    val form = VaultForm(screen, AddRoute.Args(initialValue = item), draft)
    val editor = form.editor(ciphers)
    window.launch {
        form.pages.collectLatest { form.loaded(form.fields(window)) }
    }
    val nativeCrypto = NativeAccountCryptoImpl()
    val writer = AddCipherImpl(
        modifyDatabase = editorDatabase(db),
        addFolder = object : AddFolder {
            override fun invoke(requests: Collection<AddFolderRequest>) = error("Unexpected folder creation")
        },
        resolveFolderHierarchyMode = object : ResolveFolderHierarchyMode {
            override fun invoke(accountId: AccountId) = io(FolderHierarchyMode.Path)
        },
        cryptoGenerator = crypto,
        getPasswordStrength = strength,
        gpgKeyMetadataResolver = null,
        base64Service = base64,
        pendingUploadCoordinator = PendingUploadCoordinatorImpl(FailingEncryptedFilePendingUploadService),
        nativeSave = NativeAccountSave(db, nativeCrypto, Clock.System),
        nativeBlobs = NativeBlobStore(
            db = db,
            dirProvider = object : PendingUploadDirProvider {
                override suspend fun get(scope: PendingUploadScope) = error("Unexpected attachment")
            },
            crypto = nativeCrypto,
        ),
        fileService = FileServiceImpl(),
    )
    editor.state.first { !it.checking && form.readyToSave }
    SyncEditor(screen, item, form, editor, writer).test()
}

internal fun editorDatabase(db: VaultDatabaseManager) = ModifyDatabase(
    db = db,
    getCanWrite = object : GetCanWrite {
        override fun invoke() = flowOf(true)
    },
    getWriteAccess = object : GetWriteAccess {
        override fun invoke() = flowOf(true)
    },
    queueSyncById = object : QueueSyncById {
        override fun invoke(accountId: AccountId) = io(Unit)
    },
    markBackupAsDirty = object : MarkBackupAsDirty {
        override fun invoke() = io(BackupStatus())
    },
)

internal class SyncEditor(
    screen: AddStateTestScope,
    private val item: DSecret,
    val form: VaultForm,
    private val editor: EditorController<VaultInput, VaultVersion>,
    private val writer: AddCipherImpl,
) {
    val notes = screen.textFieldHandle(VaultScalars.notes.id)
    val state = editor.state

    suspend fun resolveTitle(choice: ConflictChoice) {
        val conflict = state.first { it.review != null }
        assertFalse(conflict.canSave)
        assertNotNull(conflict.review).open()
        val dialog = assertNotNull(state.value.review?.dialog)
        val field = dialog.items.single()
        assertEquals(VaultScalars.title.id, field.id)
        dialog.choose(field.id, choice)
        assertNotNull(state.value.review?.dialog?.apply)()
    }

    suspend fun save(copy: DeletedItem? = null): String {
        val result = submit(copy)
        return result.await()
    }

    fun submit(
        copy: DeletedItem? = null,
        beforeWrite: suspend () -> Unit = {},
    ): CompletableDeferred<String> {
        assertTrue(state.value.canSubmit)
        val result = CompletableDeferred<String>()
        editor.submit(
            lease = { {} },
            copy = copy,
            capture = { form.pages.value.args.initialValue },
            write = { input, version, page ->
                // These fixtures edit scalars. Carry through the page's unchanged lists.
                val section = CreateRequest(
                    ownership2 = CreateRequest.Ownership2(item.accountId, FolderInfo.None, null, emptySet()),
                    type = item.type,
                    uris = page.uris.toPersistentList(),
                    fields = page.fields.toPersistentList(),
                    tags = page.tags.toPersistentList(),
                    links = page.links.toPersistentList(),
                    now = Clock.System.now(),
                )
                val request = input.request(section, version, form.storedIcon, copy).copy(draftLease = form.draftLease)
                beforeWrite()
                writer(mapOf(item.id.takeIf { copy == null } to request)).bind()
            },
            onSaved = { ids, _ -> result.complete(ids.single()) },
        )
        return result
    }
}
