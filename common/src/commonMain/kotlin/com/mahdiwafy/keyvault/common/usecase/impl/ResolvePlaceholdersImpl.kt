package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.usecase.ResolvePlaceholders

// Here's Keepass docs for inspiration:
// https://keepass.info/help/base/placeholders.html
class ResolvePlaceholdersImpl : ResolvePlaceholders {
    override fun invoke(
        source: String,
    ): IO<String> {
        TODO("Not yet implemented")
    }
}
