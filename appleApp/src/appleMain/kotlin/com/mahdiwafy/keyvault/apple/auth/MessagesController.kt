package com.mahdiwafy.keyvault.apple.auth

import com.mahdiwafy.keyvault.common.usecase.MessageHub
import com.mahdiwafy.keyvault.apple.core.CoreContext
import com.mahdiwafy.keyvault.apple.core.KeyVaultCancellable
import com.mahdiwafy.keyvault.platform.WindowId
import kotlinx.coroutines.launch

internal class MessagesController(
    private val ctx: CoreContext,
) {
    private val messageHub: MessageHub by lazy { ctx.koin.get() }

    fun observeMessages(
        onMessage: (MessageSnapshot) -> Unit,
    ): KeyVaultCancellable {
        // Executor-surfaced errors carry no windowId, so MessageHub broadcasts
        // them to every consumer regardless of the id registered here.
        val unregister = messageHub.register(
            key = "macos",
            windowId = WindowId(0L),
        ) { message ->
            val snapshot = message.toMessageSnapshot()
            // copy() invokes this on whichever (background) thread emitted the
            // message; deliver on the main thread like every other observer.
            ctx.scope.launch { onMessage(snapshot) }
        }
        return KeyVaultCancellable(onCancel = unregister)
    }
}
