package com.mahdiwafy.keyvault.common.model

data class GeneratorContext(
    /**
     * Hostname of the web service we are currently
     * generating email for.
     */
    val host: String?,
)
