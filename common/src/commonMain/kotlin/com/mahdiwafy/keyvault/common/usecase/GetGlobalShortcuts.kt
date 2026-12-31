package com.mahdiwafy.keyvault.common.usecase

import com.mahdiwafy.keyvault.common.model.GlobalShortcutsConfig
import kotlinx.coroutines.flow.Flow

interface GetGlobalShortcuts : () -> Flow<GlobalShortcutsConfig>
