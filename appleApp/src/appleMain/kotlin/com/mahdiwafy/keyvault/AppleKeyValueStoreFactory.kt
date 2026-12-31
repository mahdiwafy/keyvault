package com.mahdiwafy.keyvault

import com.mahdiwafy.keyvault.common.io.io
import com.mahdiwafy.keyvault.common.service.Files
import com.mahdiwafy.keyvault.common.service.keyvalue.KeyValueStore
import com.mahdiwafy.keyvault.common.service.keyvalue.KeyValueStoreFactory
import com.mahdiwafy.keyvault.common.service.keyvalue.impl.FileJsonKeyValueStoreStore
import com.mahdiwafy.keyvault.common.service.keyvalue.impl.JsonKeyValueStore
import com.mahdiwafy.keyvault.util.io.atomic.AtomicDirectoryDestination
import com.mahdiwafy.keyvault.util.io.atomic.AtomicPathComponent
import com.mahdiwafy.keyvault.util.io.resolve
import kotlinx.atomicfu.locks.SynchronizedObject
import kotlinx.atomicfu.locks.synchronized
import kotlinx.serialization.json.Json

internal class AppleKeyValueStoreFactory(
    private val json: Json,
    private val root: AtomicDirectoryDestination,
) : KeyValueStoreFactory {
    private val lock = SynchronizedObject()
    private val stores = mutableMapOf<Files, JsonKeyValueStore>()

    override fun get(file: Files): KeyValueStore = getJson(file)

    /**
     * Each file's live store is shared, so erasure resets the preferences the
     * repositories already hold instead of only deleting the files behind them.
     */
    fun getJson(file: Files): JsonKeyValueStore = synchronized(lock) {
        stores.getOrPut(file) {
            val path = root
                .resolveDirectory(AtomicPathComponent.parse("keyvalue"))
                .resolve(AtomicPathComponent.parse(file.filename))
            JsonKeyValueStore(FileJsonKeyValueStoreStore(io(path), json))
        }
    }
}
