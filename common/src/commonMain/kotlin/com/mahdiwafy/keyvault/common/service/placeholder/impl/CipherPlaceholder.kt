package com.mahdiwafy.keyvault.common.service.placeholder.impl

import arrow.core.getOrElse
import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.io.io
import com.mahdiwafy.keyvault.common.io.ioEffect
import com.mahdiwafy.keyvault.common.model.DSecret
import com.mahdiwafy.keyvault.common.service.placeholder.Placeholder
import com.mahdiwafy.keyvault.common.service.placeholder.PlaceholderScope
import com.mahdiwafy.keyvault.common.service.totp.TotpService
import kotlin.time.Instant
import kotlinx.coroutines.Dispatchers

class CipherPlaceholder(
    private val totpService: TotpService,
    private val cipher: DSecret,
    private val now: Instant,
) : Placeholder {
    override fun get(
        key: String,
    ): IO<String?>? = when {
        key.equals("uuid", ignoreCase = true) ->
            cipher.service.remote?.id.let(::io)

        key.equals("title", ignoreCase = true) ->
            cipher.name.let(::io)

        key.equals("username", ignoreCase = true) ->
            cipher.login?.username.let(::io)

        key.equals("password", ignoreCase = true) ->
            cipher.login?.password.let(::io)

        key.equals("otp", ignoreCase = true) -> run {
            val token = cipher.login?.totp?.token
                ?: return@run null.let(::io)
            ioEffect(Dispatchers.Default) {
                totpService
                    .generate(
                        token = token,
                        timestamp = now,
                    )
                    .map { it.code }
                    // re-throw the exception
                    .getOrElse { e ->
                        throw e
                    }
            }
        }

        key.equals("notes", ignoreCase = true) ->
            cipher.notes.let(::io)
        // extras
        key.equals("favorite", ignoreCase = true) ->
            cipher.favorite.toString().let(::io)
        // unknown
        else -> null
    }

    class Factory(
        private val totpService: TotpService,
    ) : Placeholder.Factory {
        override fun createOrNull(
            scope: PlaceholderScope,
        ) = CipherPlaceholder(
            totpService = totpService,
            cipher = scope.cipher,
            now = scope.now,
        )
    }
}
