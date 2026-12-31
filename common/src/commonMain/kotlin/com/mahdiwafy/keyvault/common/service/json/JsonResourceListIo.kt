package com.mahdiwafy.keyvault.common.service.json

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.io.effectMap
import com.mahdiwafy.keyvault.common.io.sharedSoftRef
import com.mahdiwafy.keyvault.common.model.FileResource
import com.mahdiwafy.keyvault.common.service.text.TextService
import com.mahdiwafy.keyvault.common.service.text.readFromResourcesAsText
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.json.Json

inline fun <reified Entity, Domain> jsonResourceListIo(
    textService: TextService,
    json: Json,
    resource: FileResource,
    tag: String,
    crossinline mapper: suspend (Entity) -> Domain,
): IO<List<Domain>> = suspend {
    textService.readFromResourcesAsText(resource)
}
    .effectMap { jsonString ->
        json.decodeFromString<List<Entity>>(jsonString)
            .map { entity ->
                mapper(entity)
            }
    }
    .sharedSoftRef(tag)
