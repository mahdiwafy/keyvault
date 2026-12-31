package com.mahdiwafy.keyvault.common.service.shortcut

import com.mahdiwafy.keyvault.common.model.GlobalShortcutAction
import com.mahdiwafy.keyvault.common.model.GlobalShortcutsConfig

/** [statuses] holds every action whenever [config] is loaded. */
data class GlobalShortcutRuntimeState(
    val config: GlobalShortcutsConfig? = null,
    val statuses: Map<GlobalShortcutAction, GlobalShortcutStatus> = emptyMap(),
)
