package com.mahdiwafy.keyvault.common.service.placeholder.impl

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.io.ioEffect
import com.mahdiwafy.keyvault.common.service.placeholder.Placeholder
import com.mahdiwafy.keyvault.common.service.placeholder.PlaceholderScope
import com.mahdiwafy.keyvault.platform.LeEnvironment

class EnvironmentPlaceholder(
) : Placeholder {
    private val regex = "^%(.+)%$".toRegex()

    override fun get(
        key: String,
    ): IO<String?>? = kotlin.run {
        val result = regex.matchEntire(key)
        if (result != null) {
            ioEffect {
                val variable = result.groupValues[1]
                LeEnvironment.getenv(variable)
            }
        } else {
            // unknown
            null
        }
    }

    class Factory : Placeholder.Factory {
        override fun createOrNull(
            scope: PlaceholderScope,
        ) = EnvironmentPlaceholder()
    }
}
