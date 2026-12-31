package com.mahdiwafy.keyvault.feature.gpgagent

import androidx.compose.foundation.layout.RowScope
import androidx.compose.material.icons.Icons
import androidx.compose.runtime.Composable
import com.mahdiwafy.keyvault.common.service.gpgagent.GpgAgentApprovalRequest
import com.mahdiwafy.keyvault.common.service.gpgagent.GpgAgentOperation
import com.mahdiwafy.keyvault.feature.agent.AgentApprovalContent
import com.mahdiwafy.keyvault.res.Res
import com.mahdiwafy.keyvault.res.agent_request_approval_sign_message_known_app
import com.mahdiwafy.keyvault.res.agent_request_approval_sign_message_unknown_app
import com.mahdiwafy.keyvault.res.agent_request_approval_sign_title
import com.mahdiwafy.keyvault.res.gpg_agent_request_approval_decrypt_message_known_app
import com.mahdiwafy.keyvault.res.gpg_agent_request_approval_decrypt_message_unknown_app
import com.mahdiwafy.keyvault.res.gpg_agent_request_approval_decrypt_title
import com.mahdiwafy.keyvault.res.protocol_gpg
import com.mahdiwafy.keyvault.ui.icons.KeyVaultGpgKey
import com.mahdiwafy.keyvault.ui.icons.icon

@Composable
fun GpgAgentApprovalContent(
    request: GpgAgentApprovalRequest,
    onDecision: (approved: Boolean, reason: String) -> Unit,
) {
    val title = when (request.operation) {
        GpgAgentOperation.SIGN -> Res.string.agent_request_approval_sign_title
        GpgAgentOperation.DECRYPT -> Res.string.gpg_agent_request_approval_decrypt_title
    }
    val messageKnownApp = when (request.operation) {
        GpgAgentOperation.SIGN -> Res.string.agent_request_approval_sign_message_known_app
        GpgAgentOperation.DECRYPT -> Res.string.gpg_agent_request_approval_decrypt_message_known_app
    }
    val messageUnknownApp = when (request.operation) {
        GpgAgentOperation.SIGN -> Res.string.agent_request_approval_sign_message_unknown_app
        GpgAgentOperation.DECRYPT -> Res.string.gpg_agent_request_approval_decrypt_message_unknown_app
    }
    AgentApprovalContent(
        request = request,
        protocol = Res.string.protocol_gpg,
        title = title,
        messageKnownApp = messageKnownApp,
        messageUnknownApp = messageUnknownApp,
        keyName = request.keyName,
        keyFingerprint = request.keyFingerprint.ifBlank { request.keygrip },
        cipherId = request.cipherId,
        keyIcon = icon<RowScope>(Icons.Outlined.KeyVaultGpgKey),
        onDecision = onDecision,
    )
}
