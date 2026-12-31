package com.mahdiwafy.keyvault.feature.duplicates.list

import com.mahdiwafy.keyvault.common.usecase.CipherDuplicatesCheck
import com.mahdiwafy.keyvault.feature.home.vault.model.VaultItem2
import com.mahdiwafy.keyvault.ui.FlatItemAction
import com.mahdiwafy.keyvault.ui.Selection
import kotlinx.coroutines.flow.StateFlow

data class DuplicatesListState(
    val onSelected: (String?) -> Unit,
    val items: List<VaultItem2>,
    val sensitivity: CipherDuplicatesCheck.Sensitivity,
    val sensitivities: List<FlatItemAction>,
    val selectionStateFlow: StateFlow<Selection?>,
)
