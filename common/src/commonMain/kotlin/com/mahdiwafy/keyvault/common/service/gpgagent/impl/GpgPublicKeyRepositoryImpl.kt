package com.mahdiwafy.keyvault.common.service.gpgagent.impl

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.io.bind
import com.mahdiwafy.keyvault.common.io.ioEffect
import com.mahdiwafy.keyvault.common.service.database.DatabaseDispatcher
import com.mahdiwafy.keyvault.common.service.database.exposed.ExposedDatabaseManager
import com.mahdiwafy.keyvault.common.service.gpgagent.GpgAgentKeyInfoRow
import com.mahdiwafy.keyvault.common.service.gpgagent.GpgCertificationAuthorityEntry
import com.mahdiwafy.keyvault.common.service.gpgagent.GpgPublicKeyEntry
import com.mahdiwafy.keyvault.common.service.gpgagent.GpgPublicKeyRepository
import com.mahdiwafy.keyvault.common.service.gpgagent.GpgPublicKeyRow
import com.mahdiwafy.keyvault.common.service.gpgagent.GpgPublicKeySnapshot
import com.mahdiwafy.keyvault.common.service.gpgagent.normalizeGpgKeygrip
import com.mahdiwafy.keyvault.dataexposed.DatabaseExposed
import kotlinx.coroutines.CoroutineDispatcher

class GpgPublicKeyRepositoryImpl(
    private val exposedDatabaseManager: ExposedDatabaseManager,
    private val dispatcher: CoroutineDispatcher,
) : GpgPublicKeyRepository {
    override fun getSnapshot(): IO<GpgPublicKeySnapshot> = daoEffect { db ->
        db.transactionWithResult {
            val publicKeys = db.gpgPublicKeyQueries
                .get()
                .executeAsList()
                .mapNotNull { entity ->
                    GpgPublicKeyRow(
                        accountId = entity.accountId,
                        cipherId = entity.cipherId,
                        publicKeyArmored = entity.publicKeyArmored
                            ?: return@mapNotNull null,
                        primaryFingerprint = entity.primaryFingerprint
                            ?: return@mapNotNull null,
                        canSign = entity.canSign,
                        canDecrypt = entity.canDecrypt,
                        name = entity.name,
                    )
                }
            val certificationAuthorities = db.gpgCertificationAuthorityQueries
                .get(::GpgCertificationAuthorityEntry)
                .executeAsList()
            GpgPublicKeySnapshot(
                publicKeys = publicKeys,
                certificationAuthorities = certificationAuthorities,
            )
        }
    }

    override fun getKeyInfo(): IO<List<GpgAgentKeyInfoRow>> = daoEffect { db ->
        db.gpgAgentKeyInfoQueries
            .get(::GpgAgentKeyInfoRow)
            .executeAsList()
    }

    override fun getKeyInfoByKeygrip(
        keygrip: String,
    ): IO<List<GpgAgentKeyInfoRow>> = daoEffect { db ->
        db.gpgAgentKeyInfoQueries
            .getByKeygrip(keygrip.normalizeGpgKeygrip(), ::GpgAgentKeyInfoRow)
            .executeAsList()
    }

    override fun replaceSnapshot(
        publicKeys: List<GpgPublicKeyEntry>,
        certificationAuthorities: List<GpgCertificationAuthorityEntry>,
    ): IO<Unit> = exposedDatabaseManager.mutate(
        "GpgPublicKeyRepository.replaceSnapshot",
    ) { db ->
        db.transaction {
            db.gpgCertificationAuthorityQueries.deleteAll()
            db.gpgAgentKeyInfoQueries.deleteAll()
            db.gpgPublicKeyQueries.deleteAll()
            publicKeys
                .distinctBy { it.accountId to it.cipherId }
                .forEach { entry ->
                    db.gpgPublicKeyQueries.insert(
                        accountId = entry.accountId,
                        cipherId = entry.cipherId,
                        publicKeyArmored = entry.publicKeyArmored,
                        primaryFingerprint = entry.primaryFingerprint,
                        canSign = entry.canSign,
                        canDecrypt = entry.canDecrypt,
                        name = entry.name,
                    )
                    entry.keyInfo
                        .filter { it.keygrip.isNotBlank() }
                        .distinctBy { it.keygrip.normalizeGpgKeygrip() }
                        .forEach { key ->
                            db.gpgAgentKeyInfoQueries.insert(
                                accountId = entry.accountId,
                                cipherId = entry.cipherId,
                                keygrip = key.keygrip.normalizeGpgKeygrip(),
                                fingerprint = key.fingerprint,
                                algorithm = key.algorithm,
                                canSign = key.canSign,
                                canDecrypt = key.canDecrypt,
                            )
                        }
                }
            certificationAuthorities
                .distinctBy { entry ->
                    Triple(entry.accountId, entry.cipherId, entry.primaryFingerprint)
                }
                .forEach { entry ->
                    db.gpgCertificationAuthorityQueries.insert(
                        accountId = entry.accountId,
                        cipherId = entry.cipherId,
                        publicKeyArmored = entry.publicKeyArmored,
                        primaryFingerprint = entry.primaryFingerprint,
                    )
                }
        }
    }

    override fun clear(): IO<Unit> =
        exposedDatabaseManager.mutate("GpgPublicKeyRepository.clear") { db ->
            db.gpgPublicKeyQueries.transaction {
                db.gpgCertificationAuthorityQueries.deleteAll()
                db.gpgAgentKeyInfoQueries.deleteAll()
                db.gpgPublicKeyQueries.deleteAll()
            }
        }

    override fun clearNames(): IO<Unit> =
        exposedDatabaseManager.mutate("GpgPublicKeyRepository.clearNames") { db ->
            db.gpgPublicKeyQueries.clearNames()
        }

    private inline fun <T> daoEffect(
        crossinline block: suspend (DatabaseExposed) -> T,
    ): IO<T> = ioEffect(dispatcher) {
        val exposedDb = exposedDatabaseManager
            .get()
            .bind()
        block(exposedDb)
    }
}
