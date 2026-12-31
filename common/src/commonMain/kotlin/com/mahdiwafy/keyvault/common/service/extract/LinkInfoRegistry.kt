package com.mahdiwafy.keyvault.common.service.extract

import com.mahdiwafy.keyvault.common.io.attempt
import com.mahdiwafy.keyvault.common.io.bind
import com.mahdiwafy.keyvault.common.model.DSecret
import com.mahdiwafy.keyvault.common.model.LinkInfo

class LinkInfoRegistry(
    private val extractors: List<LinkInfoExtractor<LinkInfo, LinkInfo>>,
) {
    suspend fun process(uri: DSecret.Uri): List<LinkInfo> {
        val allArtifacts = mutableListOf<LinkInfo>()
        var newArtifacts = listOf<LinkInfo>(
            uri,
        )
        do {
            allArtifacts.addAll(newArtifacts)

            // Generate new list of artifacts from
            // the old one.
            newArtifacts = newArtifacts
                .flatMap { linkInfo ->
                    extractors
                        .mapNotNull { extractor ->
                            val inputMatches =
                                extractor.from.isInstance(linkInfo) &&
                                        extractor.handles(linkInfo)
                            if (inputMatches) {
                                extractor.extractInfo(linkInfo)
                                    .attempt()
                                    .bind()
                                    // just ignore the ones that failed
                                    .getOrNull()
                            } else {
                                null
                            }
                        }
                }
        } while (newArtifacts.isNotEmpty())
        return allArtifacts
    }
}
