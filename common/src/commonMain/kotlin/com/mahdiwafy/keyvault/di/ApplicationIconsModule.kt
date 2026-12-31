package com.mahdiwafy.keyvault.di

import com.mahdiwafy.keyvault.common.service.http.configureKeyVaultIconHttpClient
import com.mahdiwafy.keyvault.common.service.icon.FaviconScraper
import com.mahdiwafy.keyvault.common.service.icon.IconResolver
import com.mahdiwafy.keyvault.common.service.icon.IconResolverImpl
import com.mahdiwafy.keyvault.common.usecase.GetIconImage
import com.mahdiwafy.keyvault.common.usecase.impl.GetIconImageImpl
import io.ktor.client.HttpClient
import org.koin.core.qualifier.named
import org.koin.dsl.bind
import org.koin.dsl.module
import org.koin.plugin.module.dsl.single

class ApplicationIconsModule {
    val module = module {
        // Shares the transport of the curl client; closing
        // this client leaves the borrowed engine open.
        single<HttpClient>(named("icons")) {
            val engine = get<HttpClient>(named("curl")).engine
            HttpClient(engine) {
                configureKeyVaultIconHttpClient()
            }
        }
        single<FaviconScraper> {
            FaviconScraper(
                httpClient = get(named("icons")),
                json = get(),
            )
        }
        single<IconResolver> {
            IconResolverImpl(
                getVaultSession = get(),
                accountIconServerSessionAccess = get(),
                getWebsiteIcons = get(),
                getAppIcons = get(),
                faviconScraper = get(),
                googlePlayParser = get(),
                appStoreParser = get(),
                httpClient = get(named("icons")),
            )
        }
        single<GetIconImageImpl>() bind GetIconImage::class
    }
}
