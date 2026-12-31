package com.mahdiwafy.keyvault.feature.gpgagent.history

import androidx.compose.runtime.Immutable
import arrow.optics.optics
import com.mahdiwafy.keyvault.common.model.GpgUsageHistoryRequestType
import com.mahdiwafy.keyvault.common.model.GpgUsageHistoryResponseType
import com.mahdiwafy.keyvault.common.model.GroupableShapeItem
import com.mahdiwafy.keyvault.common.model.ShapeState
import com.mahdiwafy.keyvault.feature.agent.history.AgentHistoryDetails
import kotlin.time.Instant
import kotlin.uuid.Uuid

@Immutable
@optics
sealed interface GpgAgentHistoryItem {
    companion object

    val id: String

    @Immutable
    data class Section(
        override val id: String = Uuid.random().toString(),
        val text: String? = null,
        val caps: Boolean = true,
    ) : GpgAgentHistoryItem {
        companion object
    }

    @Immutable
    data class Value(
        override val id: String,
        val caller: String,
        val description: String,
        val formattedDate: String,
        val responseText: String,
        val request: GpgUsageHistoryRequestType,
        val response: GpgUsageHistoryResponseType,
        val createdAt: Instant,
        val details: AgentHistoryDetails,
        val onClick: (() -> Unit)? = null,
        val shapeState: Int = ShapeState.ALL,
    ) : GpgAgentHistoryItem, GroupableShapeItem<Value> {
        companion object;

        override fun withShape(shape: Int) = copy(shapeState = shape)
    }
}
