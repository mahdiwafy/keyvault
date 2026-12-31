package com.mahdiwafy.keyvault.common.exception

class KeePassDatabaseModifiedExternallyException(
    message: String,
    cause: Throwable? = null,
) : IllegalStateException(message, cause)
