package com.mahdiwafy.keyvault.feature.feedback

import androidx.compose.runtime.Composable
import com.mahdiwafy.keyvault.common.model.Loadable
import com.mahdiwafy.keyvault.feature.auth.common.TextFieldModel
import com.mahdiwafy.keyvault.feature.auth.common.textFieldHandle
import com.mahdiwafy.keyvault.feature.navigation.NavigationIntent
import com.mahdiwafy.keyvault.feature.navigation.state.PersistedStorage
import com.mahdiwafy.keyvault.feature.navigation.state.RememberStateFlowScope
import com.mahdiwafy.keyvault.feature.navigation.state.produceScreenState
import com.mahdiwafy.keyvault.presentation.feedback.FeedbackEffect
import com.mahdiwafy.keyvault.presentation.feedback.FeedbackTextState
import com.mahdiwafy.keyvault.presentation.feedback.FeedbackValidationError
import com.mahdiwafy.keyvault.presentation.feedback.feedbackStateProducer
import com.mahdiwafy.keyvault.res.Res
import com.mahdiwafy.keyvault.res.error_must_not_be_blank
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

@Composable
fun produceFeedbackScreenState(): Loadable<FeedbackState> = produceScreenState(
    key = "feedback",
    initial = Loadable.Loading,
) {
    feedbackScreenStateProducer()
}

suspend fun RememberStateFlowScope.feedbackScreenStateProducer(
    messageStorage: PersistedStorage? = null,
): Flow<Loadable<FeedbackState>> {
    val storage = messageStorage ?: kotlin.run {
        val disk = loadDiskHandle("feedback")
        PersistedStorage.InDisk(disk)
    }
    val messageHandle = textFieldHandle(
        key = "message",
        storage = storage,
    )
    val producer = feedbackStateProducer(
        messageFlow = messageHandle.sink.map { cell ->
            FeedbackTextState(
                id = messageHandle.id,
                text = cell.text,
                revision = cell.revision,
            )
        },
        onMessageChange = messageHandle::onChange,
        onSetMessage = messageHandle::setText,
        onEffect = { effect ->
            when (effect) {
                is FeedbackEffect.SendEmail -> {
                    navigate(
                        NavigationIntent.NavigateToEmail(
                            email = effect.email,
                            subject = getFeedbackSubject(),
                            body = effect.body,
                        ),
                    )
                }
            }
        },
    )

    return producer
        .map { state ->
            val message = state.message
            val error = when (message.error) {
                FeedbackValidationError.MUST_NOT_BE_BLANK -> {
                    translate(Res.string.error_must_not_be_blank)
                }
                null -> null
            }
            FeedbackState(
                message = TextFieldModel(
                    id = message.id,
                    text = message.text,
                    textRevision = message.revision,
                    error = error?.takeUnless { message.text.isEmpty() },
                    onChange = state.onMessageChange,
                    onSetText = state.onSetMessage,
                ),
                onSendClick = state.onSendClick,
                onClear = state.onClear,
            )
        }
        .map { state ->
            Loadable.Ok(state)
        }
}
