package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.model.DAccount
import com.mahdiwafy.keyvault.common.model.DCollection
import com.mahdiwafy.keyvault.common.model.DFolder
import com.mahdiwafy.keyvault.common.model.DOrganization
import com.mahdiwafy.keyvault.common.model.DSecret
import com.mahdiwafy.keyvault.common.model.DTag
import com.mahdiwafy.keyvault.common.service.logging.LogRepositoryBridge
import com.mahdiwafy.keyvault.common.usecase.CipherSnapshot
import com.mahdiwafy.keyvault.common.usecase.CipherSnapshotKey
import com.mahdiwafy.keyvault.common.usecase.GetAccounts
import com.mahdiwafy.keyvault.common.usecase.GetCipherSnapshots
import com.mahdiwafy.keyvault.common.usecase.GetCollections
import com.mahdiwafy.keyvault.common.usecase.GetFolders
import com.mahdiwafy.keyvault.common.usecase.GetOrganizations
import com.mahdiwafy.keyvault.common.usecase.GetTags
import com.mahdiwafy.keyvault.common.usecase.WindowCoroutineScope
import com.mahdiwafy.keyvault.feature.home.vault.VaultRoute
import com.mahdiwafy.keyvault.feature.home.vault.search.engine.DefaultSearchExecutor
import com.mahdiwafy.keyvault.feature.home.vault.search.engine.DefaultSearchTokenizer
import com.mahdiwafy.keyvault.feature.home.vault.search.engine.DefaultVaultSearchIndexBuilder
import com.mahdiwafy.keyvault.feature.home.vault.search.engine.EvaluationTraceEvent
import com.mahdiwafy.keyvault.feature.home.vault.search.engine.IndexTraceEvent
import com.mahdiwafy.keyvault.feature.home.vault.search.engine.IndexTracePhase
import com.mahdiwafy.keyvault.feature.home.vault.search.engine.ItemTraceEvent
import com.mahdiwafy.keyvault.feature.home.vault.search.engine.QueryTraceEvent
import com.mahdiwafy.keyvault.feature.home.vault.search.engine.SurfaceTraceEvent
import com.mahdiwafy.keyvault.feature.home.vault.search.engine.VAULT_SEARCH_SURFACE_QUICK_SEARCH
import com.mahdiwafy.keyvault.feature.home.vault.search.engine.VAULT_SEARCH_SURFACE_VAULT_LIST
import com.mahdiwafy.keyvault.feature.home.vault.search.query.compiler.DefaultVaultSearchQueryCompiler
import com.mahdiwafy.keyvault.feature.home.vault.search.query.parser.DefaultVaultSearchParser
import com.mahdiwafy.keyvault.feature.home.vault.search.engine.VaultSearchTraceSink
import com.mahdiwafy.keyvault.feature.home.vault.search.engine.Bm25SearchScorer
import com.mahdiwafy.keyvault.keyvault.test.createSecret
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull

class GetVaultSearchIndexImplTest {
    @Test
    fun `shared corpus is built once for multiple surfaces`() = runTest {
        val traceSink = SharedCorpusRecordingVaultSearchTraceSink()
        val tokenizer = DefaultSearchTokenizer()
        val builder = DefaultVaultSearchIndexBuilder(
            tokenizer = tokenizer,
            scorer = Bm25SearchScorer(),
            executor = DefaultSearchExecutor(),
            parser = DefaultVaultSearchParser(),
            compiler = DefaultVaultSearchQueryCompiler(tokenizer),
            traceSink = traceSink,
        )
        val cipherSnapshotsFlow = MutableStateFlow(
            listOf(
                CipherSnapshot(
                    cipher = createSecret(
                        id = "alpha",
                        name = "Alpha Account",
                        login = DSecret.Login(username = "alice@example.com"),
                    ),
                    key = CipherSnapshotKey(
                        cipherId = "alpha",
                        dataRevCounter = 0L,
                    ),
                ),
            ),
        )
        val dispatcher = StandardTestDispatcher(testScheduler)
        val useCase = GetVaultSearchIndexImpl(
            logRepository = LogRepositoryBridge(emptyList()),
            getCipherSnapshots = cipherSnapshotsUseCase(cipherSnapshotsFlow),
            getAccounts = flowUseCase(MutableStateFlow<List<DAccount>>(emptyList())),
            getFolders = flowUseCase(MutableStateFlow<List<DFolder>>(emptyList())),
            getTags = flowUseCase(MutableStateFlow<List<DTag>>(emptyList())),
            getCollections = flowUseCase(MutableStateFlow<List<DCollection>>(emptyList())),
            getOrganizations = flowUseCase(MutableStateFlow<List<DOrganization>>(emptyList())),
            searchIndexBuilder = builder,
            windowCoroutineScope = object : WindowCoroutineScope, CoroutineScope by backgroundScope {},
            dispatcher = dispatcher,
        )

        val vaultIndex = async { useCase(VAULT_SEARCH_SURFACE_VAULT_LIST).first() }
        val quickIndex = async { useCase(VAULT_SEARCH_SURFACE_QUICK_SEARCH).first() }
        val query = "alpha"
        val vaultPlan = vaultIndex.await().compile(query, VaultRoute.Args.SearchBy.ALL)
        val quickPlan = quickIndex.await().compile(query, VaultRoute.Args.SearchBy.ALL)

        assertNotNull(vaultPlan)
        assertNotNull(quickPlan)
        assertEquals(
            1,
            traceSink.indexEvents.count { it.phase == IndexTracePhase.Finish },
        )
        assertEquals(
            listOf(VAULT_SEARCH_SURFACE_VAULT_LIST, VAULT_SEARCH_SURFACE_QUICK_SEARCH),
            traceSink.queryEvents.map(QueryTraceEvent::surface),
        )
    }
}

private fun cipherSnapshotsUseCase(
    flow: Flow<List<CipherSnapshot>>,
): GetCipherSnapshots = object : GetCipherSnapshots {
    override fun invoke(): Flow<List<CipherSnapshot>> = flow
}

private fun flowUseCase(
    flow: Flow<List<DAccount>>,
): GetAccounts = object : GetAccounts {
    override fun invoke(): Flow<List<DAccount>> = flow
}

private fun flowUseCase(
    flow: Flow<List<DFolder>>,
): GetFolders = object : GetFolders {
    override fun invoke(): Flow<List<DFolder>> = flow
}

private fun flowUseCase(
    flow: Flow<List<DTag>>,
): GetTags = object : GetTags {
    override fun invoke(): Flow<List<DTag>> = flow
}

private fun flowUseCase(
    flow: Flow<List<DCollection>>,
): GetCollections = object : GetCollections {
    override fun invoke(): Flow<List<DCollection>> = flow
}

private fun flowUseCase(
    flow: Flow<List<DOrganization>>,
): GetOrganizations = object : GetOrganizations {
    override fun invoke(): Flow<List<DOrganization>> = flow
}

private class SharedCorpusRecordingVaultSearchTraceSink : VaultSearchTraceSink {
    override val isEnabled: Boolean = true

    val indexEvents = mutableListOf<IndexTraceEvent>()
    val queryEvents = mutableListOf<QueryTraceEvent>()

    override fun index(event: IndexTraceEvent) {
        indexEvents += event
    }

    override fun query(event: QueryTraceEvent) {
        queryEvents += event
    }

    override fun evaluation(event: EvaluationTraceEvent) = Unit

    override fun item(event: ItemTraceEvent) = Unit

    override fun surface(event: SurfaceTraceEvent) = Unit
}
