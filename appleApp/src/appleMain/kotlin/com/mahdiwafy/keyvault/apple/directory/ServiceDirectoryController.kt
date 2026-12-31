package com.mahdiwafy.keyvault.apple.directory

import com.mahdiwafy.keyvault.apple.core.CoreContext
import com.mahdiwafy.keyvault.apple.core.KeyVaultCancellable
import com.mahdiwafy.keyvault.apple.core.collectOnMain
import com.mahdiwafy.keyvault.common.service.justdeleteme.JustDeleteMeService
import com.mahdiwafy.keyvault.common.service.justgetmydata.JustGetMyDataService
import com.mahdiwafy.keyvault.common.usecase.GetPasskeys
import com.mahdiwafy.keyvault.common.usecase.GetTwoFa
import com.mahdiwafy.keyvault.platform.recordException
import com.mahdiwafy.keyvault.apple.core.EntryListQuery
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flow

/** Factories and domain loading only. Mutable screen state belongs to each list session. */
internal class ServiceDirectoryController(private val ctx: CoreContext) {
    fun createListSession(
        scope: CoroutineScope,
        kind: String,
        query: MutableStateFlow<EntryListQuery>,
        onOpen: (String) -> Unit,
        onChange: (ServiceDirectorySnapshot) -> Unit,
    ) = ServiceDirectoryListSession(scope, query, { loadEntries(kind) }, onOpen, onChange)

    // Catalog failures become a terminal error snapshot; cancellation still propagates.
    @Suppress("TooGenericExceptionCaught")
    fun observeServiceDirectoryDetail(
        kind: String,
        itemId: String,
        onChange: (ServiceDirectoryDetailSnapshot) -> Unit,
    ): KeyVaultCancellable = ctx.launchObserver {
        flow {
            emit(ServiceDirectoryDetailSnapshot.empty)
            try {
                val items = directoryRows(loadEntries(kind))
                val detail = items.firstOrNull { it.id == itemId }?.entry?.detail
                emit(detail ?: ServiceDirectoryDetailSnapshot.empty.copy(loaded = true, notFound = true))
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                recordException(e)
                emit(ServiceDirectoryDetailSnapshot.empty.copy(loaded = true, failed = true))
            }
        }.collectOnMain(onChange)
    }

    private suspend fun loadEntries(kind: String): List<DirectoryEntry> = with(ctx.koin) {
        val titles = directoryLinkTitles(get())
        when (kind) {
            DIRECTORY_KIND_PASSKEYS -> get<GetPasskeys>()()().map {
                DirectoryEntry(it.id, it.name, it.documentation, it.toServiceDirectoryDetailSnapshot(titles))
            }
            DIRECTORY_KIND_TWO_FA -> get<GetTwoFa>()()().map {
                DirectoryEntry(it.name, it.name, it.documentation, it.toServiceDirectoryDetailSnapshot(titles))
            }
            DIRECTORY_KIND_GET_MY_DATA -> get<JustGetMyDataService>().get()().map {
                DirectoryEntry(it.name, it.name, it.url, it.toServiceDirectoryDetailSnapshot(titles))
            }
            DIRECTORY_KIND_DELETE_ACCOUNT -> get<JustDeleteMeService>().get()().map {
                DirectoryEntry(it.name, it.name, it.url, it.toServiceDirectoryDetailSnapshot(titles))
            }
            else -> error("Unknown directory kind: $kind")
        }
    }
}

internal data class DirectoryEntry(
    val key: String,
    val name: String,
    val faviconUrl: String?,
    val detail: ServiceDirectoryDetailSnapshot,
)
