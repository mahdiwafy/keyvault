package com.mahdiwafy.keyvault.common.exception

import com.mahdiwafy.keyvault.common.service.shortcut.GlobalShortcutError

class GlobalShortcutException(
    val error: GlobalShortcutError,
    cause: Throwable? = null,
) : RuntimeException("Global shortcut operation failed: $error", cause)
