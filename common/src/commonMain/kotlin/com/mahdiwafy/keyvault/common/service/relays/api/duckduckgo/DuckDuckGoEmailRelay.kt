package com.mahdiwafy.keyvault.common.service.relays.api.duckduckgo

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.io.ioEffect
import com.mahdiwafy.keyvault.common.model.GeneratorContext
import com.mahdiwafy.keyvault.common.service.relays.api.EmailRelay
import com.mahdiwafy.keyvault.common.service.relays.api.KEY_API_KEY
import com.mahdiwafy.keyvault.common.service.relays.api.apiKeySchema
import com.mahdiwafy.keyvault.common.service.relays.api.relayJson
import com.mahdiwafy.keyvault.common.service.relays.api.requireRawApiKey
import com.mahdiwafy.keyvault.common.service.relays.api.requireRelayAlias
import com.mahdiwafy.keyvault.res.*
import com.mahdiwafy.keyvault.res.Res
import io.ktor.client.HttpClient
import io.ktor.client.request.bearerAuth
import io.ktor.client.request.post
import kotlinx.collections.immutable.ImmutableMap
import kotlinx.collections.immutable.persistentMapOf
import org.jetbrains.compose.resources.DrawableResource

class DuckDuckGoEmailRelay(
    private val httpClient: HttpClient,
) : EmailRelay {
    companion object {
        private const val ENDPOINT = "https://quack.duckduckgo.com/api/email/addresses"

        private const val HINT_API_KEY =
            "xxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxx"
    }

    override val type = "DuckDuckGo"

    override val name = "DuckDuckGo"

    override val iconRes: DrawableResource
        get() = Res.drawable.ic_logo_email_relay_duckduckgo

    override val docUrl =
        "https://bitwarden.com/help/generator/#tab-duckduckgo-3Uj911RtQsJD9OAhUuoKrz"

    override val schema = persistentMapOf(
        KEY_API_KEY to apiKeySchema(HINT_API_KEY),
    )

    override fun generate(
        context: GeneratorContext,
        config: ImmutableMap<String, String>,
    ): IO<String> = ioEffect {
        val apiKey = config.requireRawApiKey()
        // https://duckduckgo.com/email/
        val response = httpClient
            .post(ENDPOINT) {
                bearerAuth(apiKey)
            }
        val result = response.relayJson()
        val aliasPrefix = result.requireRelayAlias("address")
        "$aliasPrefix@duck.com"
    }
}
