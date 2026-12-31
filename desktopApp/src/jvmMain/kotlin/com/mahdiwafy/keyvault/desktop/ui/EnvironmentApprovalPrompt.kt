package com.mahdiwafy.keyvault.desktop.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.mahdiwafy.keyvault.common.service.environment.EnvironmentAccess
import com.mahdiwafy.keyvault.common.service.environment.EnvironmentApprovalRequest
import com.mahdiwafy.keyvault.common.service.environment.EnvironmentRepository
import com.mahdiwafy.keyvault.common.service.environment.ensureElevatedAccess
import com.mahdiwafy.keyvault.feature.environments.approval.EnvironmentApprovalContent

/** The body of an environment approval prompt, inside the shared agent window. */
@Composable
internal fun EnvironmentApprovalPrompt(
    repository: EnvironmentRepository,
    access: EnvironmentAccess,
    request: EnvironmentApprovalRequest,
    onDecision: (approved: Boolean, reason: String) -> Unit,
) {
    ApprovalPrompt(
        requestId = request.id,
        requiresIdentity = request.requiresIdentity,
        expiresAt = request.expiresAt,
        confirm = { verify ->
            access.ensureElevatedAccess(request, verify)
        },
        onDecision = onDecision,
    ) { controls ->
        val state by repository.state.collectAsState()
        EnvironmentApprovalContent(
            request = request,
            state = state,
            busy = controls.busy,
            onDeny = controls.onDeny,
            onAllow = controls.onAllow,
        )
    }
}
