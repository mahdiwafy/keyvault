package com.mahdiwafy.keyvault.common.service.placeholder.impl

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.io.ioEffect
import com.mahdiwafy.keyvault.common.service.placeholder.Placeholder
import com.mahdiwafy.keyvault.common.service.placeholder.PlaceholderScope
import com.mahdiwafy.keyvault.common.service.placeholder.util.Parser
import com.mahdiwafy.keyvault.common.usecase.GetTotpCode

class TextReplaceRegexPlaceholder(
) : Placeholder {
    private val parser = Parser(
        name = "t-replace-rx",
        count = 3,
    )

    override fun get(
        key: String,
    ): IO<String?>? {
        val params = parser.parse(key)
            ?: return null
        val regex = params.params.getOrNull(0)
        val replacement = params.params.getOrNull(1)
        if (
            regex == null ||
            replacement == null
        ) {
            return null
        }

        return ioEffect {
            val rg = regex.toRegex()
            rg.replace(params.value, replacement)
        }
    }

    class Factory : Placeholder.Factory {
        override fun createOrNull(
            scope: PlaceholderScope,
        ) = TextReplaceRegexPlaceholder()
    }
}
