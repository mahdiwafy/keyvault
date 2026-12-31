package com.mahdiwafy.keyvault.util.io

@RequiresOptIn(
    level = RequiresOptIn.Level.WARNING,
    message = "This is an internal KeyVault I/O API.",
)
@Retention(AnnotationRetention.BINARY)
annotation class InternalKeyVaultIoApi
