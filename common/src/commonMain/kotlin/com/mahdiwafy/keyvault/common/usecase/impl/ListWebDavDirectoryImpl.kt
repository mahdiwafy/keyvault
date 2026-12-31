package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.io.ioEffect
import com.mahdiwafy.keyvault.common.service.webdav.WebDavClientFactory
import com.mahdiwafy.keyvault.common.service.webdav.toWebDavAuthorization
import com.mahdiwafy.keyvault.common.usecase.ListWebDavDirectory
import com.mahdiwafy.keyvault.util.webdav.WebDavClientConfig

class ListWebDavDirectoryImpl(
    private val clientFactory: WebDavClientFactory,
) : ListWebDavDirectory {
    override fun invoke(
        request: ListWebDavDirectory.Request,
    ): IO<List<ListWebDavDirectory.Child>> = ioEffect {
        val client = clientFactory.create(
            WebDavClientConfig(
                baseUrl = request.rootUrl,
                authorization = request.credentials?.toWebDavAuthorization(),
                noCache = true,
            ),
        )
        try {
            client.listChildren(request.path)
                .map { resource ->
                    ListWebDavDirectory.Child(
                        path = resource.path,
                        name = resource.name,
                        isCollection = resource.isCollection,
                        size = resource.size,
                        lastModified = resource.lastModified,
                    )
                }
        } finally {
            client.close()
        }
    }
}
