package com.mahdiwafy.keyvault.common.service.justgetmydata.impl

import com.mahdiwafy.keyvault.common.io.attempt
import com.mahdiwafy.keyvault.common.io.bind
import com.mahdiwafy.keyvault.common.model.FileResource
import com.mahdiwafy.keyvault.common.service.json.jsonResourceListIo
import com.mahdiwafy.keyvault.common.service.justgetmydata.JustGetMyDataService
import com.mahdiwafy.keyvault.common.service.justgetmydata.JustGetMyDataServiceInfo
import com.mahdiwafy.keyvault.common.service.text.TextService
import com.mahdiwafy.keyvault.common.service.tld.TldService
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

@Serializable
data class JustGetMyDataEntity(
    val name: String,
    @SerialName("domains")
    val domains: Set<String> = emptySet(),
    val url: String? = null,
    val difficulty: String? = null,
    val notes: String? = null,
    val email: String? = null,
    @SerialName("email_subject")
    val emailSubject: String? = null,
    @SerialName("email_body")
    val emailBody: String? = null,
)

fun JustGetMyDataEntity.toDomain(
    additionalDomain: String?,
) = kotlin.run {
    val newDomains = if (additionalDomain != null) {
        domains + additionalDomain
    } else {
        domains
    }
    JustGetMyDataServiceInfo(
        name = name,
        domains = newDomains,
        url = url,
        difficulty = difficulty,
        notes = notes,
        email = email,
        emailSubject = emailSubject,
        emailBody = emailBody,
    )
}

class JustGetMyDataServiceImpl(
    private val textService: TextService,
    private val tldService: TldService,
    private val json: Json,
) : JustGetMyDataService {
    companion object {
        private const val TAG = "JustGetMyDataService"
    }

    private val hostRegex = "://(.*@)?([^/]+)".toRegex()

    private val listIo = jsonResourceListIo(
        textService = textService,
        json = json,
        resource = FileResource.justGetMyData,
        tag = TAG,
    ) { entity: JustGetMyDataEntity ->
        val host = entity.url
            ?.let { url ->
                val result = hostRegex.find(url)
                result?.groupValues?.getOrNull(2) // get the host
            }
        val domain = host?.let {
            tldService.getDomainName(host)
                .attempt()
                .bind()
                .getOrNull()
        }
        entity.toDomain(
            additionalDomain = domain,
        )
    }

    override fun get() = listIo
}
