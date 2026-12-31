package com.mahdiwafy.keyvault.feature.cliagent.history

import androidx.compose.runtime.Immutable
import com.mahdiwafy.keyvault.ui.FlatItemAction
import kotlinx.collections.immutable.ImmutableList

@Immutable
data class CliAgentHistoryState(
    val subtitle: String?,
    val options: ImmutableList<FlatItemAction>,
    val items: ImmutableList<CliAgentHistoryItem>,
)
