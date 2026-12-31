package com.mahdiwafy.keyvault.desktop.ui

import com.mahdiwafy.keyvault.common.model.ToastMessage
import com.mahdiwafy.keyvault.common.service.agent.AgentFailure
import com.mahdiwafy.keyvault.common.usecase.ShowMessage
import com.mahdiwafy.keyvault.feature.loading.getErrorReadableMessage
import com.mahdiwafy.keyvault.feature.navigation.state.TranslatorScope
import com.mahdiwafy.keyvault.res.Res
import com.mahdiwafy.keyvault.res.error_failed_agent_start
import org.jetbrains.compose.resources.StringResource

/**
 * Tells the user that the agent of [protocol] failed: on the first failure
 * of a streak, and once the supervisor gives up on restarting it.
 */
internal suspend fun showAgentFailure(
    failure: AgentFailure,
    protocol: StringResource,
    translatorScope: TranslatorScope,
    showMessage: ShowMessage,
) {
    if (failure.attempt != 1 && failure.willRetry) return
    val text = getErrorReadableMessage(failure.error, translatorScope)
        .title
    val msg = ToastMessage(
        type = ToastMessage.Type.ERROR,
        title = translatorScope.translate(
            Res.string.error_failed_agent_start,
            translatorScope.translate(protocol),
        ),
        text = text,
    )
    showMessage.copy(msg)
}
