package com.mahdiwafy.keyvault.provider.keyvault

import platform.Foundation.NSURL

internal actual fun canonicalRelayHost(host: String): String? = NSURL.URLWithString("https://$host/")?.host
