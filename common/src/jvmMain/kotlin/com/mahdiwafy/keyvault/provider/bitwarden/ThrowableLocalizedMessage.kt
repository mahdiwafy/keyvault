package com.mahdiwafy.keyvault.provider.bitwarden

internal actual fun Throwable.localizedMessageOrNull(): String? = localizedMessage ?: message
