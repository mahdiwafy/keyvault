package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.exception.GravatarDisabledException
import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.io.ioEffect
import com.mahdiwafy.keyvault.common.service.crypto.CryptoGenerator
import com.mahdiwafy.keyvault.common.usecase.GetGravatar
import com.mahdiwafy.keyvault.common.usecase.GetGravatarUrl
import com.mahdiwafy.keyvault.common.util.toHex
import com.mahdiwafy.keyvault.feature.favicon.GravatarUrl
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first

class GetGravatarUrlImpl(
    private val cryptoGenerator: CryptoGenerator,
    private val getGravatar: GetGravatar,
) : GetGravatarUrl {
    private val emailPlusAddressingRegex = "\\+.+(?=@)".toRegex()

    override fun invoke(
        email: String,
    ): IO<GravatarUrl> = ioEffect(Dispatchers.Default) {
        val gravatarEnabled = getGravatar()
            .first()
        if (!gravatarEnabled) {
            throw GravatarDisabledException()
        }

        val emailHash = run {
            // https://en.gravatar.com/site/implement/hash/
            val sanitizedEmail = transformEmail(email)
            val sanitizedEmailBytes = sanitizedEmail.encodeToByteArray()
            cryptoGenerator.hashMd5(sanitizedEmailBytes)
                .toHex()
        }
        val gravatarUrl = "https://www.gravatar.com/avatar/$emailHash?s=200&r=pg&d=404"
        GravatarUrl(gravatarUrl)
    }

    private fun transformEmail(email: String): String = email
        .trim()
        .replace(emailPlusAddressingRegex, "")
        .lowercase()

}
