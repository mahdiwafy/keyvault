package com.mahdiwafy.keyvault.common.service.vault.impl

import com.mahdiwafy.keyvault.common.io.flatten
import com.mahdiwafy.keyvault.common.io.ioEffect
import com.mahdiwafy.keyvault.common.model.MasterKdfVersion
import com.mahdiwafy.keyvault.common.model.MasterKey
import com.mahdiwafy.keyvault.common.model.PersistedSession
import com.mahdiwafy.keyvault.common.service.Files
import com.mahdiwafy.keyvault.common.service.keyvalue.KeyValueStore
import com.mahdiwafy.keyvault.common.service.keyvalue.SecureKeyValueStore
import com.mahdiwafy.keyvault.common.service.keyvalue.getObject
import com.mahdiwafy.keyvault.common.service.text.Base64Service
import com.mahdiwafy.keyvault.common.service.vault.KeyReadWriteRepository
import kotlin.time.Instant
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

/**
 * @author Wafy
 */
class KeyRepositoryImpl(
    private val store: KeyValueStore,
    private val json: Json,
    private val base64Service: Base64Service,
) : KeyReadWriteRepository {
    private val dataPref = store.getObject(
        key = "data2",
        defaultValue = null,
        serialize = { key ->
            if (key == null) {
                return@getObject ""
            }

            json.encodeToString(key)
        },
        deserialize = { data ->
            if (data.isBlank()) {
                return@getObject null
            }
            // If any exception happens, we just assume that the data
            // is not present at all. Note: this implicitly clears
            // the local data of the user.
            kotlin.runCatching {
                json.decodeFromString<PersistedSessionEntity>(data)
            }.getOrNull()
        },
    )

    init {
        // Double check that we store the
        // fingerprint in the secure store.
        require(store is SecureKeyValueStore) {
            "Master key repository should be using a secure store. " +
                    "Current use of ${store::class.simpleName} is probably a mistake."
        }
    }

    override fun put(session: PersistedSession?) = ioEffect {
        val entity = if (session != null) {
            val masterKeyVersion = session.masterKey.version.raw
            val masterKeyBase64 = base64Service
                .encodeToString(session.masterKey.byteArray)
            PersistedSessionEntity(
                masterKeyVersion = masterKeyVersion,
                masterKeyBase64 = masterKeyBase64,
                createdAt = session.createdAt,
                persistedAt = session.persistedAt,
            )
        } else {
            null
        }
        dataPref.setAndCommit(entity)
    }.flatten()

    override fun get(): Flow<PersistedSession?> = dataPref
        .map { entity ->
            if (entity != null) {
                val masterKeyVersion = MasterKdfVersion.fromRaw(entity.masterKeyVersion)
                val masterKeyBytes = base64Service.decode(entity.masterKeyBase64)
                PersistedSession(
                    masterKey = MasterKey(
                        version = masterKeyVersion,
                        byteArray = masterKeyBytes,
                    ),
                    createdAt = entity.createdAt,
                    persistedAt = entity.persistedAt,
                )
            } else {
                null
            }
        }
}

@Serializable
data class PersistedSessionEntity(
    val masterKeyBase64: String,
    val masterKeyVersion: Int = MasterKdfVersion.V0.raw,
    val createdAt: Instant,
    val persistedAt: Instant,
)
