package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.io.effectMap
import com.mahdiwafy.keyvault.common.service.justgetmydata.JustGetMyDataService
import com.mahdiwafy.keyvault.common.service.justgetmydata.JustGetMyDataServiceInfo
import com.mahdiwafy.keyvault.common.usecase.GetJustGetMyDataByUrl
import com.mahdiwafy.keyvault.common.util.parseHttpUrlHostOrNull

class GetJustGetMyDataByUrlImpl(
    private val justGetMyDataService: JustGetMyDataService,
) : GetJustGetMyDataByUrl {
    override fun invoke(
        url: String,
    ): IO<JustGetMyDataServiceInfo?> = justGetMyDataService.get()
        .effectMap { list ->
            match(url, list)
        }

    fun match(url: String, list: List<JustGetMyDataServiceInfo>) = kotlin.run {
        val host = parseHost(url)
            ?: return@run null
        val result = list
            .firstOrNull { host in it.domains }
        result
    }

    // The "www" subdomain is ignored in the database, however
    // it's only "www". Other subdomains, such as "photos",
    // should be respected.
    private fun parseHost(url: String) = parseHttpUrlHostOrNull(
        url = url,
        removeWww = true,
    )
}
