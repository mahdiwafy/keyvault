package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.exception.GlobalShortcutException
import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.model.GlobalShortcutAction
import com.mahdiwafy.keyvault.common.model.GlobalShortcutConfig
import com.mahdiwafy.keyvault.common.service.shortcut.GlobalShortcutController
import com.mahdiwafy.keyvault.common.usecase.PutGlobalShortcut

class PutGlobalShortcutImpl(
    private val controller: GlobalShortcutController,
) : PutGlobalShortcut {
    override fun invoke(
        action: GlobalShortcutAction,
        transform: (GlobalShortcutConfig) -> GlobalShortcutConfig,
    ): IO<Unit> = {
        controller.update(action, transform)
            ?.let { throw GlobalShortcutException(it) }
    }
}
