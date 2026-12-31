package com.mahdiwafy.keyvault.common.service.gpgagent.impl

import com.mahdiwafy.keyvault.common.io.bind
import com.mahdiwafy.keyvault.common.io.throwIfFatalOrCancellation
import com.mahdiwafy.keyvault.common.model.CipherFilterContext
import com.mahdiwafy.keyvault.common.model.DSecret
import com.mahdiwafy.keyvault.common.model.GpgAgentFilter
import com.mahdiwafy.keyvault.common.service.crypto.GpgKeyMetadataResolver
import com.mahdiwafy.keyvault.common.service.crypto.GpgKeyMetadataResolverUnsupported
import com.mahdiwafy.keyvault.common.service.crypto.toGpgRevocationKeyCandidates
import com.mahdiwafy.keyvault.common.service.gpgagent.GpgAgentSecret
import com.mahdiwafy.keyvault.common.service.gpgagent.GpgCertificationAuthorityEntry
import com.mahdiwafy.keyvault.common.service.gpgagent.GpgPublicKeyCatalog
import com.mahdiwafy.keyvault.common.service.gpgagent.GpgPublicKeyEntry
import com.mahdiwafy.keyvault.common.service.gpgagent.GpgPublicKeyRepository
import com.mahdiwafy.keyvault.common.service.gpgagent.GpgPublicKeySyncer
import com.mahdiwafy.keyvault.common.service.gpgagent.filterGpgCiphers
import com.mahdiwafy.keyvault.common.service.gpgagent.resolveAuthorizationOrClear
import com.mahdiwafy.keyvault.common.service.gpgagent.toGpgCertificationAuthorityEntries
import com.mahdiwafy.keyvault.common.service.gpgagent.toGpgPublicKeyEntry
import com.mahdiwafy.keyvault.common.service.logging.LogLevel
import com.mahdiwafy.keyvault.common.service.logging.LogRepository
import com.mahdiwafy.keyvault.common.service.logging.postDebug
import com.mahdiwafy.keyvault.common.usecase.GetCiphers
import com.mahdiwafy.keyvault.common.usecase.GetGpgAgent
import com.mahdiwafy.keyvault.common.usecase.GetGpgAgentDisplayKeyNames
import com.mahdiwafy.keyvault.common.usecase.GetGpgAgentFilter
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

class GpgPublicKeySyncerImpl(
    private val filterContext: CipherFilterContext,
    private val getCiphers: GetCiphers,
    private val getGpgAgent: GetGpgAgent,
    private val getGpgAgentFilter: GetGpgAgentFilter,
    private val getGpgAgentDisplayKeyNames: GetGpgAgentDisplayKeyNames,
    private val gpgPublicKeyRepository: GpgPublicKeyRepository,
    private val logRepository: LogRepository,
    private val gpgKeyMetadataResolver: GpgKeyMetadataResolver = GpgKeyMetadataResolverUnsupported,
    private val defaultDispatcher: CoroutineDispatcher = Dispatchers.Default,
    private val catalog: GpgPublicKeyCatalog = GpgPublicKeyCatalog.current,
) : GpgPublicKeySyncer {
    companion object {
        private const val TAG = "GpgPublicKeySyncer"
    }

    override fun launch(scope: CoroutineScope): Job = scope.launch {
        syncStates().collectLatest { state ->
            try {
                applySyncState(state)
            } catch (e: Exception) {
                e.throwIfFatalOrCancellation()
                logRepository.post(
                    tag = TAG,
                    message = "Failed to sync exposed GPG public key metadata: ${e.message}",
                    level = LogLevel.ERROR,
                )
            }
        }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    private fun syncStates(): Flow<SyncState> {
        val syncStateFlow = getGpgAgent()
            .distinctUntilChanged()
            .flatMapLatest { gpgAgentEnabled ->
                if (!gpgAgentEnabled) {
                    return@flatMapLatest flowOf(SyncState.Disabled)
                }

                combine(
                    catalogInputFlow(),
                    getGpgAgentDisplayKeyNames(),
                ) { catalogInput, displayKeyNames ->
                    SyncState.Enabled(
                        entries = mapSecretsToEntries(
                            secrets = catalogInput.filteredSecrets,
                            displayKeyNames = displayKeyNames,
                        ),
                        certificationAuthorities = catalogInput.certificationAuthorities,
                    )
                }
            }
            .distinctUntilChanged()
            .flowOn(defaultDispatcher)
        return syncStateFlow
    }

    private fun catalogInputFlow(): Flow<CatalogInput> = combine(
        getCiphers(),
        getGpgAgentFilter().map { it.normalize() },
    ) { ciphers, filter ->
        createCatalogInput(ciphers, filter)
    }.distinctUntilChanged()

    private suspend fun createCatalogInput(
        ciphers: List<DSecret>,
        filter: GpgAgentFilter,
    ): CatalogInput {
        val candidateRevocationKeys = ciphers.toGpgRevocationKeyCandidates()
        // One filter pass admits ciphers for both the catalog and the trust
        // authorities, so the two surfaces provably see the same cipher set.
        // Both surfaces only accept live GPG key ciphers, so the filter never
        // needs to see the rest of the vault.
        val filteredCiphers = filter.filterGpgCiphers(filterContext, ciphers)
        val filteredSecrets = mutableListOf<GpgAgentSecret>()
        val certificationAuthorities = mutableListOf<GpgCertificationAuthorityEntry>()
        filteredCiphers.forEach { cipher ->
            val secret = catalog.secretOrNull(cipher)
            if (secret != null) {
                val resolved = secret.resolveAuthorizationOrClear(
                    resolver = gpgKeyMetadataResolver,
                    candidateRevocationKeys = candidateRevocationKeys,
                    logRepository = logRepository,
                    tag = TAG,
                )
                filteredSecrets += resolved
                certificationAuthorities += resolved.toGpgCertificationAuthorityEntries()
            } else {
                certificationAuthorities += cipher.toGpgCertificationAuthorityEntries(
                    resolver = gpgKeyMetadataResolver,
                    candidateRevocationKeys = candidateRevocationKeys,
                    logRepository = logRepository,
                    tag = TAG,
                )
            }
        }
        logRepository.postDebug(TAG) {
            "catalog_input ciphers=${ciphers.size} filtered=${filteredCiphers.size} " +
                    "gpg_items=${filteredSecrets.size} filter_active=${filter.isActive} " +
                    "certification_authorities=${certificationAuthorities.size}"
        }
        return CatalogInput(
            filteredSecrets = filteredSecrets,
            certificationAuthorities = certificationAuthorities,
        )
    }

    private suspend fun applySyncState(state: SyncState) {
        when (state) {
            SyncState.Disabled -> {
                gpgPublicKeyRepository.clear()
                    .bind()
                logRepository.postDebug(TAG) {
                    "catalog_cleared reason=providers_disabled"
                }
            }

            is SyncState.Enabled -> {
                gpgPublicKeyRepository
                    .replaceSnapshot(
                        publicKeys = state.entries,
                        certificationAuthorities = state.certificationAuthorities,
                    )
                    .bind()
                logRepository.postDebug(TAG) {
                    "catalog_synced ciphers=${state.entries.size} " +
                            "key_info=${state.entries.sumOf { it.keyInfo.size }} " +
                            "certification_authorities=${state.certificationAuthorities.size}"
                }
            }
        }
    }

    private fun mapSecretsToEntries(
        secrets: List<GpgAgentSecret>,
        displayKeyNames: Boolean,
    ): List<GpgPublicKeyEntry> {
        val entries = secrets.map { secret ->
            secret.toGpgPublicKeyEntry(
                name = secret.cipher.name.takeIf { displayKeyNames },
                catalog = catalog,
            )
        }
        logRepository.postDebug(TAG) {
            "catalog_built source=${secrets.size} entries=${entries.size} " +
                    "key_info=${entries.sumOf { it.keyInfo.size }} " +
                    "missing_public_key=${entries.count { it.publicKeyArmored == null }} " +
                    "missing_fingerprint=${entries.count { it.primaryFingerprint == null }}"
        }
        return entries
    }

    private sealed interface SyncState {
        data object Disabled : SyncState

        data class Enabled(
            val entries: List<GpgPublicKeyEntry>,
            val certificationAuthorities: List<GpgCertificationAuthorityEntry>,
        ) : SyncState
    }

    private data class CatalogInput(
        val filteredSecrets: List<GpgAgentSecret>,
        val certificationAuthorities: List<GpgCertificationAuthorityEntry>,
    )
}
