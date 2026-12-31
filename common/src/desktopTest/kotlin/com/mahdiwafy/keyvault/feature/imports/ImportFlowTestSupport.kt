package com.mahdiwafy.keyvault.feature.imports

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.model.Password
import com.mahdiwafy.keyvault.common.model.ToastMessage
import com.mahdiwafy.keyvault.common.model.create.CreateRequest
import com.mahdiwafy.keyvault.common.service.backup.BackupStoreConfig
import com.mahdiwafy.keyvault.common.service.crypto.GpgOpenPgpPrivateKey
import com.mahdiwafy.keyvault.common.service.file.FileService
import com.mahdiwafy.keyvault.common.service.imports.BackupImportService
import com.mahdiwafy.keyvault.common.service.imports.ImportAttachmentSink
import com.mahdiwafy.keyvault.common.service.imports.ImportError
import com.mahdiwafy.keyvault.common.service.imports.ImportFormat
import com.mahdiwafy.keyvault.common.service.imports.ImportFormatId
import com.mahdiwafy.keyvault.common.service.imports.ImportInput
import com.mahdiwafy.keyvault.common.service.imports.ImportOpenResult
import com.mahdiwafy.keyvault.common.service.imports.ImportPlan
import com.mahdiwafy.keyvault.common.service.imports.ImportResult
import com.mahdiwafy.keyvault.common.service.imports.ImportService
import com.mahdiwafy.keyvault.common.service.imports.ImportSourceSnapshot
import com.mahdiwafy.keyvault.common.service.imports.OpenedImportSource
import com.mahdiwafy.keyvault.common.service.imports.importSkips
import com.mahdiwafy.keyvault.common.usecase.DateFormatter
import com.mahdiwafy.keyvault.common.usecase.GetGpgDecryptionKeys
import com.mahdiwafy.keyvault.feature.auth.common.TextCell
import com.mahdiwafy.keyvault.feature.auth.common.TextFieldHandle
import com.mahdiwafy.keyvault.feature.filepicker.FilePickerResult
import com.mahdiwafy.keyvault.feature.navigation.state.RememberStateFlowScope
import com.mahdiwafy.keyvault.platform.leParseUri
import java.lang.reflect.Proxy
import kotlin.time.Instant
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import org.jetbrains.compose.resources.StringResource

internal class ImportFlowTestSupport(testScope: CoroutineScope) {
    val password = TextFieldHandle(MutableStateFlow(TextCell("secret")))
    val format = ImportFormat(ImportFormatId.Bitwarden, "Bitwarden", extensions = listOf("json"))
    val passFormat = ImportFormat(
        id = ImportFormatId.Pass,
        title = "pass",
        extensions = listOf("zip"),
        decryptsWithGpgKeys = true,
    )
    val gpgKeys = listOf(GpgOpenPgpPrivateKey("private-key", preferredFingerprint = "fingerprint"))

    /** How many times the flow read the vault's GPG keys. */
    var gpgKeyReads = 0

    /** Every file the flow opened: its format and the GPG keys it got. */
    val openedFiles = mutableListOf<Pair<ImportFormatId, List<GpgOpenPgpPrivateKey>>>()
    val requests = mutableListOf<CompletableDeferred<ImportResult>>()
    val deletedFiles = mutableListOf<String>()
    val opened = mutableListOf<TestBackup>()
    val result = ImportResult.Success(
        ImportPlan(
            source = ImportPlan.Source(),
            folders = listOf(ImportPlan.Folder("folder", null, "Folder")),
            items = emptyList(),
            skips = importSkips(),
        ),
    )
    val attachmentResult = ImportResult.Success(
        ImportPlan(
            source = ImportPlan.Source(),
            folders = emptyList(),
            items = listOf(
                ImportPlan.Item(
                    request = CreateRequest(
                        title = "Item",
                        now = Instant.fromEpochSeconds(0),
                    ),
                    folderKey = null,
                    attachments = listOf(ImportPlan.Attachment("ref", "file.txt", 1)),
                ),
            ),
            skips = importSkips(),
        ),
    )
    val unreadable = ImportResult.Failure(ImportError.Unreadable)
    val translations = mutableListOf<StringResource>()
    val messages = mutableListOf<ToastMessage>()
    val scope = proxy<RememberStateFlowScope> { name, args ->
        when (name) {
            "getScreenScope", "getAppScope" -> testScope
            "translate" -> {
                (args[0] as? StringResource)?.let { translations += it }
                "Translated"
            }
            "message" -> messages.add(args[0] as ToastMessage)
            else -> error("Unexpected scope call: $name")
        }
    }
    private val fileService = proxy<FileService> { name, args ->
        check(name == "deleteManagedSourceFile")
        deletedFiles += args[0] as String
        Unit
    }
    val steps = scope.importSteps(fileService)
    val sources = ImportSourceFlow(
        scope = scope,
        steps = steps,
        importService = object : ImportService {
            override val formats = listOf(format)
            override fun open(
                format: ImportFormatId,
                input: ImportInput,
                password: Password?,
                gpgPrivateKeys: List<GpgOpenPgpPrivateKey>,
                keyFile: ImportInput?,
            ): OpenedImportSource {
                openedFiles += format to gpgPrivateKeys
                return TestFile()
            }
        },
        backupImportService = object : BackupImportService {
            override suspend fun open(
                store: BackupStoreConfig,
                password: Password?,
                expectedRepoId: String?,
            ): ImportOpenResult {
                val backup = TestBackup()
                opened += backup
                return ImportOpenResult.Success(backup)
            }
        },
        fileService = fileService,
        dateFormatter = proxy<DateFormatter> { _, _ -> "Date" },
        getGpgDecryptionKeys = object : GetGpgDecryptionKeys {
            override fun invoke(): IO<List<GpgOpenPgpPrivateKey>> = {
                gpgKeyReads++
                gpgKeys
            }
        },
        passwordHandle = password,
        onOpen = {},
    )

    fun filePrompt(name: String = "export.json") = Step.Password(
        ImportSourceRef.File(
            format,
            FilePickerResult(leParseUri("file:///tmp/$name"), name, null),
        ),
    )

    fun backupPrompt() = Step.Password(ImportSourceRef.Backup(BackupStoreConfig.Local("/tmp/backup")))

    /** The file of a [filePrompt]. */
    fun uriOf(prompt: Step.Password) = (prompt.source as ImportSourceRef.File).file.uri.toString()

    private suspend fun awaitParse(): ImportResult {
        val request = CompletableDeferred<ImportResult>()
        requests += request
        return request.await()
    }

    inner class TestFile : OpenedImportSource {
        override val snapshots = emptyList<ImportSourceSnapshot>()
        override suspend fun parse(snapshotId: String?, now: Instant): ImportResult = awaitParse()
        override suspend fun <T> extract(
            refs: Set<String>,
            sink: ImportAttachmentSink<T>,
        ): Map<String, T> = error("Unexpected extraction")

        override suspend fun close() = Unit
    }

    inner class TestBackup : OpenedImportSource {
        var closed = false
        override val snapshots = listOf(
            ImportSourceSnapshot("snapshot", Instant.fromEpochSeconds(0), 1, 0),
        )
        override suspend fun parse(snapshotId: String?, now: Instant): ImportResult = awaitParse()
        override suspend fun <T> extract(
            refs: Set<String>,
            sink: ImportAttachmentSink<T>,
        ): Map<String, T> = error("Unexpected extraction")

        override suspend fun close() {
            closed = true
        }
    }
}

private inline fun <reified T> proxy(
    crossinline call: (String, Array<out Any?>) -> Any?,
): T = Proxy.newProxyInstance(T::class.java.classLoader, arrayOf(T::class.java)) { _, method, args ->
    call(method.name, args ?: emptyArray())
} as T
