package com.mahdiwafy.keyvault.feature.home.vault.add

import com.mahdiwafy.keyvault.common.model.create.CreateRequest
import com.mahdiwafy.keyvault.feature.editor.model.EditorItem
import kotlinx.coroutines.flow.Flow

data class SshKeySection(
    val capture: () -> CreateRequest.SshKey,
    val items: List<EditorItem>,
)

internal data class GpgKeySection(
    val capture: () -> CreateRequest.GpgKey?,
    val saveEnabled: Flow<Boolean>,
    val items: List<EditorItem>,
)
