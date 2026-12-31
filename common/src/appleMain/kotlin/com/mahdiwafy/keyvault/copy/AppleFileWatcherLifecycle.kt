package com.mahdiwafy.keyvault.copy

internal expect suspend fun watchAppleFileWatcherLifecycle(
    onForegroundChanged: (Boolean) -> Unit,
): Nothing
