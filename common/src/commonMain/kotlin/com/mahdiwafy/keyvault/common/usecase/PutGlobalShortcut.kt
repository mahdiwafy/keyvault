package com.mahdiwafy.keyvault.common.usecase

import com.mahdiwafy.keyvault.common.exception.GlobalShortcutException
import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.model.GlobalShortcutAction
import com.mahdiwafy.keyvault.common.model.GlobalShortcutConfig

interface PutGlobalShortcut {
    /**
     * Returns an effect that applies [transform] to the [action]'s latest saved
     * configuration, and throws [GlobalShortcutException] if the update is rejected.
     */
    operator fun invoke(
        action: GlobalShortcutAction,
        transform: (GlobalShortcutConfig) -> GlobalShortcutConfig,
    ): IO<Unit>
}
