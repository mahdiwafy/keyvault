package com.mahdiwafy.keyvault.feature.yubikey

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import arrow.core.left
import arrow.core.right
import com.mahdiwafy.keyvault.common.model.PureYubiKeyAuthPrompt
import com.mahdiwafy.keyvault.common.model.YubiKeyAuthPrompt
import com.mahdiwafy.keyvault.ui.CollectedEffect
import com.mahdiwafy.keyvault.util.yubikey.YubiKeyOperation
import com.mahdiwafy.keyvault.util.yubikey.YubiKeyResult
import kotlinx.coroutines.flow.Flow

@Composable
actual fun YubiKeyPromptEffect(flow: Flow<PureYubiKeyAuthPrompt>) {
    val state = remember { mutableStateOf<YubiKeyAuthPrompt?>(null) }
    val launcher = rememberLauncherForActivityResult(remember { YubiKeyActivityContract() }) { result ->
        val prompt = state.value
        state.value = null
        if (prompt != null) {
            prompt.onComplete(result.mapCatching { (it as YubiKeyResult.Response).bytes }.fold(
                onSuccess = { it.right() },
                onFailure = { it.asYubiKeyAppException(YubiKeyOperation.Kind.ChallengeResponse).left() },
            ))
        }
    }
    CollectedEffect(flow) { event ->
        val prompt = event as? YubiKeyAuthPrompt ?: return@CollectedEffect
        state.value = prompt
        launcher.launch(YubiKeyOperation.ChallengeResponse(prompt.slot, prompt.challenge))
    }
}
