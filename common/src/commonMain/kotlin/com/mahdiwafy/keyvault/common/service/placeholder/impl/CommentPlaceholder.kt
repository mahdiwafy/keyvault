package com.mahdiwafy.keyvault.common.service.placeholder.impl

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.io.io
import com.mahdiwafy.keyvault.common.service.placeholder.Placeholder
import com.mahdiwafy.keyvault.common.service.placeholder.PlaceholderScope

class CommentPlaceholder(
) : Placeholder {
    override fun get(
        key: String,
    ): IO<String?>? = when {
        // Comment; is removed.
        key.startsWith("c:") ->
            null.let(::io)
        // unknown
        else -> null
    }

    class Factory : Placeholder.Factory {
        override fun createOrNull(
            scope: PlaceholderScope,
        ) = CommentPlaceholder()
    }
}
