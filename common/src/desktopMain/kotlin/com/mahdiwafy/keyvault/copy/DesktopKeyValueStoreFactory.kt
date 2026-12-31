package com.mahdiwafy.keyvault.copy

import com.mahdiwafy.keyvault.common.io.map
import com.mahdiwafy.keyvault.common.service.Files
import com.mahdiwafy.keyvault.common.service.keyvalue.KeyValueStore
import com.mahdiwafy.keyvault.common.service.keyvalue.KeyValueStoreFactory
import com.mahdiwafy.keyvault.common.service.keyvalue.impl.FileJsonKeyValueStoreStore
import com.mahdiwafy.keyvault.common.service.keyvalue.impl.JsonKeyValueStore
import com.mahdiwafy.keyvault.util.io.atomic.AtomicPathComponent
import com.mahdiwafy.keyvault.util.io.resolve
import kotlinx.serialization.json.Json

class DesktopKeyValueStoreFactory(
    private val dataDirectory: DataDirectory,
    private val json: Json,
) : KeyValueStoreFactory {
    private val stores = mutableMapOf<Files, KeyValueStore>()

    override fun get(file: Files): KeyValueStore = synchronized(stores) {
        stores.getOrPut(file) {
            // Never read or persist a session key next to a portable vault.
            if (file == Files.KEY && dataDirectory.portableRoot != null) {
                return@getOrPut JsonKeyValueStore()
            }
            JsonKeyValueStore(
                FileJsonKeyValueStoreStore(
                    fileIo = dataDirectory.data().map {
                        dataDirectory.atomicDataDirectory()
                            .resolve(AtomicPathComponent.parse(file.filename))
                    },
                    json = json,
                ),
            )
        }
    }
}
