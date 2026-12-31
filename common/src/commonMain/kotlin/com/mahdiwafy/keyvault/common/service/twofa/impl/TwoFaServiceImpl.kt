package com.mahdiwafy.keyvault.common.service.twofa.impl

import com.mahdiwafy.keyvault.build.FileHashes
import com.mahdiwafy.keyvault.common.model.FileResource
import com.mahdiwafy.keyvault.common.service.json.jsonResourceListIo
import com.mahdiwafy.keyvault.common.service.text.TextService
import com.mahdiwafy.keyvault.common.service.twofa.TwoFaService
import com.mahdiwafy.keyvault.common.service.twofa.TwoFaServiceInfo
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

@Serializable
data class TfaEntity(
    val name: String,
    val domain: String,
    @SerialName("additional-domains")
    val domains: Set<String> = emptySet(),
    val url: String? = null,
    val documentation: String? = null,
    val notes: String? = null,
    val tfa: Set<String> = emptySet(),
)

fun TfaEntity.toDomain() = kotlin.run {
    TwoFaServiceInfo(
        name = name,
        domain = domain,
        domains = domains + domain,
        url = url,
        documentation = documentation,
        notes = notes,
        tfa = tfa,
    )
}

class TwoFaServiceImpl(
    private val textService: TextService,
    private val json: Json,
) : TwoFaService {
    companion object {
        private const val TAG = "TwoFaService"
    }

    private val listIo = jsonResourceListIo(
        textService = textService,
        json = json,
        resource = FileResource.tfa,
        tag = TAG,
    ) { entity: TfaEntity ->
        entity.toDomain()
    }

    override val version: String
        get() = FileHashes.tfa

    override fun get() = listIo
}
