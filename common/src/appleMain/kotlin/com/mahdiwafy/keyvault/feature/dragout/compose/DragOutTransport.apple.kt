package com.mahdiwafy.keyvault.feature.dragout.compose

import androidx.compose.ui.node.CompositionLocalConsumerModifierNode
import com.mahdiwafy.keyvault.feature.dragout.model.DragOutSource
import com.mahdiwafy.keyvault.feature.dragout.model.DragPayload

// The native Apple detail views drag through NSItemProvider and AppKit instead of Compose.
internal actual fun CompositionLocalConsumerModifierNode.prepareDragOut(payload: DragPayload): PreparedDragOut? = null

internal actual fun CompositionLocalConsumerModifierNode.promiseDragOut(source: DragOutSource): PreparedDragOut? = null
