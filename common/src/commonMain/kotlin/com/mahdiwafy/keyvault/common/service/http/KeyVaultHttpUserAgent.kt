package com.mahdiwafy.keyvault.common.service.http

enum class KeyVaultHttpUserAgent {
    /** Identifies as the Bitwarden client of the current platform. */
    Bitwarden,

    /** Identifies as curl, for requests to non-Bitwarden services. */
    Curl,
}
