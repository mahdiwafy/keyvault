@file:JvmName("GeneratorStateUtils")

package com.mahdiwafy.keyvault.feature.generator.history

import kotlin.jvm.JvmName

import androidx.compose.runtime.Immutable
import com.mahdiwafy.keyvault.ui.FlatItemAction
import com.mahdiwafy.keyvault.ui.Selection
import kotlinx.collections.immutable.ImmutableList

@Immutable
data class GeneratorHistoryState(
    val selection: Selection?,
    val options: ImmutableList<FlatItemAction>,
    val items: ImmutableList<GeneratorHistoryItem>,
)
