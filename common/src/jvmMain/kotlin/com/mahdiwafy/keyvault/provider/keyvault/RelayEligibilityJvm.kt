package com.mahdiwafy.keyvault.provider.keyvault

import okhttp3.HttpUrl.Companion.toHttpUrlOrNull

internal actual fun canonicalRelayHost(host: String): String? = "https://$host/".toHttpUrlOrNull()?.host
