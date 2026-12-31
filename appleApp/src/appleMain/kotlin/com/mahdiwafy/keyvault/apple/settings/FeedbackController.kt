package com.mahdiwafy.keyvault.apple.settings

import com.mahdiwafy.keyvault.common.model.getOrNull
import com.mahdiwafy.keyvault.feature.feedback.FeedbackState
import com.mahdiwafy.keyvault.feature.feedback.feedbackScreenStateProducer
import com.mahdiwafy.keyvault.feature.navigation.state.PersistedStorage
import com.mahdiwafy.keyvault.feature.navigation.NavigationIntent
import com.mahdiwafy.keyvault.apple.core.CoreContext
import com.mahdiwafy.keyvault.apple.core.launchOnMainWhileActive
import com.mahdiwafy.keyvault.apple.core.collectOnMain
import com.mahdiwafy.keyvault.apple.core.newHeadlessStateFlowScope
import com.mahdiwafy.keyvault.apple.core.toMailtoUrl
import kotlinx.coroutines.CoroutineScope

data class FeedbackSnapshot(
    val loaded: Boolean = false,
    val message: String = "",
    /** Bumps only on a programmatic write so the Swift buffer adopts it; see TextFieldModel. */
    val messageRevision: Int = 0,
    val error: String? = null,
    val canSend: Boolean = false,
) {
    companion object {
        val empty = FeedbackSnapshot()
    }
}

/**
 * In the navigation stack, input and Send are routed per instance: [produceFeedbackInto] hands back the live
 * [FeedbackState] so they reach the producer's closures. The producer needs no session-scoped use cases (only the
 * core screen-state storage), so it runs on `ctx.koin` (the root DI) rather than the session scope.
 */
internal class FeedbackController(
    private val ctx: CoreContext,
) {
    fun makeFeedbackSession(openUrl: (String) -> Unit): FeedbackSession = FeedbackSession { publish ->
        ctx.launchObserver {
            val interceptor: (NavigationIntent) -> Boolean = { intent ->
                if (intent is NavigationIntent.NavigateToEmail) {
                    launchOnMainWhileActive(ctx.scope) { openUrl(intent.toMailtoUrl()) }
                    true
                } else {
                    false
                }
            }
            produceFeedbackInto(this, interceptor) { snapshot, state ->
                publish(
                    snapshot,
                    FeedbackActions(
                        setMessage = state?.message?.onChange,
                        submit = state?.onSendClick,
                    ),
                )
            }
        }
    }

    suspend fun produceFeedbackInto(
        scope: CoroutineScope,
        interceptor: (NavigationIntent) -> Boolean,
        publish: suspend (FeedbackSnapshot, FeedbackState?) -> Unit,
    ) {
        val producerFlow = ctx.koin.newHeadlessStateFlowScope("feedback", scope, interceptor)
            .feedbackScreenStateProducer(messageStorage = PersistedStorage.InMemory)
        producerFlow.collectOnMain { loadable ->
            val state = loadable.getOrNull()
            val snapshot = if (state == null) {
                FeedbackSnapshot.empty
            } else {
                FeedbackSnapshot(
                    loaded = true,
                    message = state.message.text,
                    messageRevision = state.message.textRevision,
                    error = state.message.error,
                    canSend = state.onSendClick != null,
                )
            }
            publish(snapshot, state)
        }
    }
}
