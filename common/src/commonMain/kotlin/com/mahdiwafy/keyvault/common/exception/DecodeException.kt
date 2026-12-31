package com.mahdiwafy.keyvault.common.exception

class DecodeException(
    message: String,
    exception: Throwable,
) : RuntimeException(message, exception)
