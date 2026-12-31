package com.mahdiwafy.keyvault.common.service.clipboard

import com.mahdiwafy.keyvault.common.util.flow.EventFlow
import com.mahdiwafy.keyvault.platform.WindowId
import kotlinx.coroutines.flow.Flow

class ClipboardEventBus {
    private val copyEventsSink = EventFlow<ClipboardEvent>()

    val copyEvents: Flow<ClipboardEvent>
        get() = copyEventsSink

    fun post(event: ClipboardEvent) {
        copyEventsSink.emit(event)
    }
}

sealed interface ClipboardEvent {
    val windowId: WindowId

    data class Copy(
        override val windowId: WindowId,
    ) : ClipboardEvent
}
