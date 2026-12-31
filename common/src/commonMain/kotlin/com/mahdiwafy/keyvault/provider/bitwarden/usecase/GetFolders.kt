package com.mahdiwafy.keyvault.provider.bitwarden.usecase

import com.mahdiwafy.keyvault.common.model.DFolder
import com.mahdiwafy.keyvault.common.service.logging.LogRepository
import com.mahdiwafy.keyvault.common.usecase.GetFolders
import com.mahdiwafy.keyvault.common.usecase.WindowCoroutineScope
import com.mahdiwafy.keyvault.common.util.withLogTimeOfFirstEvent
import com.mahdiwafy.keyvault.provider.bitwarden.mapper.toDomain
import com.mahdiwafy.keyvault.provider.bitwarden.repository.BitwardenFolderRepository
import kotlin.coroutines.CoroutineContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.shareIn

/**
 * @author Wafy
 */
class GetFoldersImpl(
    private val logRepository: LogRepository,
    private val folderRepository: BitwardenFolderRepository,
    private val windowCoroutineScope: WindowCoroutineScope,
    private val dispatcher: CoroutineContext = Dispatchers.Default,
) : GetFolders {
    companion object {
        private const val TAG = "GetFolders.bitwarden"
    }

    private val sharedFlow = folderRepository
        .getWithRevisions()
        .map { list ->
            list
                .distinctBy { (folder, _) -> folder.folderId to folder.accountId }
                .map { (folder, revision) -> folder.toDomain(revision) }
        }
        .withLogTimeOfFirstEvent(logRepository, TAG)
        .flowOn(dispatcher)
        .shareIn(windowCoroutineScope, SharingStarted.WhileSubscribed(5000L), replay = 1)

    override fun invoke(): Flow<List<DFolder>> = sharedFlow
}
