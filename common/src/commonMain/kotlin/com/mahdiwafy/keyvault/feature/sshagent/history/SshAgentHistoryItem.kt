package com.mahdiwafy.keyvault.feature.sshagent.history

import androidx.compose.runtime.Immutable
import arrow.optics.optics
import com.mahdiwafy.keyvault.common.model.GroupableShapeItem
import com.mahdiwafy.keyvault.common.model.ShapeState
import com.mahdiwafy.keyvault.feature.agent.history.AgentHistoryDetails
import com.mahdiwafy.keyvault.common.model.SshUsageHistoryRequestType
import com.mahdiwafy.keyvault.common.model.SshUsageHistoryResponseType
import kotlin.time.Instant
import kotlin.uuid.Uuid

@Immutable
@optics
sealed interface SshAgentHistoryItem {
    companion object

    val id: String

    @Immutable
    data class Section(
        override val id: String = Uuid.random().toString(),
        val text: String? = null,
        val caps: Boolean = true,
    ) : SshAgentHistoryItem {
        companion object
    }

    @Immutable
    data class Value(
        override val id: String,
        val caller: String,
        val description: String,
        val formattedDate: String,
        val responseText: String,
        val request: SshUsageHistoryRequestType,
        val response: SshUsageHistoryResponseType,
        val createdAt: Instant,
        val details: AgentHistoryDetails,
        val onClick: (() -> Unit)? = null,
        val shapeState: Int = ShapeState.ALL,
    ) : SshAgentHistoryItem, GroupableShapeItem<Value> {
        companion object;

        override fun withShape(shape: Int) = copy(shapeState = shape)
    }
}
