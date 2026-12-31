package com.mahdiwafy.keyvault.common.service.icon.coil

import coil3.ComponentRegistry
import coil3.annotation.ExperimentalCoilApi
import coil3.network.DeDupeConcurrentRequestStrategy
import com.mahdiwafy.keyvault.common.service.icon.IconResolver
import com.mahdiwafy.keyvault.feature.favicon.AppIconUrl
import com.mahdiwafy.keyvault.feature.favicon.FaviconUrl
import com.mahdiwafy.keyvault.feature.favicon.IconRequest
import com.mahdiwafy.keyvault.feature.favicon.IosAppIconUrl
import com.mahdiwafy.keyvault.feature.favicon.RemoteIconUrl

@OptIn(ExperimentalCoilApi::class)
fun ComponentRegistry.Builder.installIconRequestComponents(
    resolver: IconResolver,
) {
    // Rows of the same website load the same icon at the same
    // time; only one of them should read the website.
    val concurrentRequestStrategy = DeDupeConcurrentRequestStrategy()
    add(IconRequestFetcher.Factory<FaviconUrl>(resolver, concurrentRequestStrategy))
    add(IconRequestFetcher.Factory<RemoteIconUrl>(resolver, concurrentRequestStrategy))
    add(IconRequestFetcher.Factory<IosAppIconUrl>(resolver, concurrentRequestStrategy))
    add(
        AppIconFetcher.Factory(
            storeFactory = IconRequestFetcher.Factory(resolver, concurrentRequestStrategy),
        ),
    )
    add(IconRequestKeyer(), IconRequest::class)
}
