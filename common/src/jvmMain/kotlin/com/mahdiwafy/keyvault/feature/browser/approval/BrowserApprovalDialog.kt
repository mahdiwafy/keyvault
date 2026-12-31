package com.mahdiwafy.keyvault.feature.browser.approval

import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import com.mahdiwafy.keyvault.common.service.agent.MAX_AGENT_CALLER_APP_BUNDLE_PATH_LENGTH
import com.mahdiwafy.keyvault.common.service.agent.MAX_AGENT_CALLER_NAME_LENGTH
import com.mahdiwafy.keyvault.common.service.agent.sanitizedAgentDisplayValue
import com.mahdiwafy.keyvault.common.service.browser.BrowserApprovalRequest
import com.mahdiwafy.keyvault.common.service.browser.BrowserExtensionSession
import com.mahdiwafy.keyvault.common.service.browser.toCallerIdentity
import com.mahdiwafy.keyvault.feature.agent.AgentApprovalDialog
import com.mahdiwafy.keyvault.feature.agent.rememberAgentApprovalCallerInfo
import com.mahdiwafy.keyvault.feature.browserextension.protocol.BrowserOrigin
import com.mahdiwafy.keyvault.feature.browserextension.protocol.BrowserTransport
import com.mahdiwafy.keyvault.res.Res
import com.mahdiwafy.keyvault.res.browser_extension_approval_origin
import com.mahdiwafy.keyvault.res.browser_extension_approval_unidentified_extension
import com.mahdiwafy.keyvault.res.browser_extension_approval_unverified
import com.mahdiwafy.keyvault.res.browser_extension_approval_websocket
import com.mahdiwafy.keyvault.res.ipc_approval_approve
import com.mahdiwafy.keyvault.res.ipc_approval_deny
import org.jetbrains.compose.resources.stringResource

/**
 * The approval window of a browser extension's [request]: names the browser
 * and its extension, and denies or approves it.
 *
 * @param iconCompact See [AgentApprovalDialog].
 * @param message The message, given the name of the browser if known: the
 *   name of its pairing, or else of the verified browser.
 */
@Composable
internal fun BrowserApprovalDialog(
    request: BrowserApprovalRequest,
    icon: ImageVector,
    title: String,
    message: @Composable (who: String?) -> AnnotatedString,
    confirmEnabled: Boolean,
    onDeny: () -> Unit,
    onAllow: () -> Unit,
    iconCompact: Boolean = false,
    content: @Composable ColumnScope.() -> Unit,
) {
    val session = request.session
    val callerIdentity = remember(session.caller) {
        session.caller.toCallerIdentity()
    }
    val callerInfo = rememberAgentApprovalCallerInfo(callerIdentity)
    val pairingName = remember(request.pairingName) {
        request.pairingName.sanitizedAgentDisplayValue(MAX_AGENT_CALLER_NAME_LENGTH)
    }
    AgentApprovalDialog(
        icon = {
            Icon(
                modifier = if (iconCompact) Modifier else Modifier.fillMaxSize(),
                imageVector = icon,
                contentDescription = null,
            )
        },
        iconBadgePadding = 0.dp,
        iconCompact = iconCompact,
        title = title,
        // A release names the browser by its pairing, a pairing by the verified browser.
        message = { who -> message(pairingName ?: who) },
        callerInfo = callerInfo,
        details = browserApprovalDetails(request, callerInfo?.secondaryLabel),
        expiresAt = request.expiresAt,
        cancelText = stringResource(Res.string.ipc_approval_deny),
        confirmText = stringResource(Res.string.ipc_approval_approve),
        confirmEnabled = confirmEnabled,
        onCancel = onDeny,
        onConfirm = onAllow,
        content = content,
    )
}

/** The lines about the browser: what KeyVault can't verify, the process, and the extension. */
@Composable
private fun browserApprovalDetails(
    request: BrowserApprovalRequest,
    callerDetails: String?,
): List<String> {
    val session = request.session
    val origin = remember(session.origin) {
        session.origin.sanitizedAgentDisplayValue(MAX_AGENT_CALLER_APP_BUNDLE_PATH_LENGTH)
    }
    return browserConnectionNotes(session) + listOfNotNull(
        callerDetails,
        origin?.let { stringResource(Res.string.browser_extension_approval_origin, it) },
    )
}

/**
 * What KeyVault can't check about the browser of the [session]: over
 * WebSocket any local program may connect, and a Firefox or Safari origin
 * names no extension; over native messaging, an unverified connector may be
 * another program.
 */
@Composable
fun browserConnectionNotes(
    session: BrowserExtensionSession,
): List<String> = when (session.transport) {
    BrowserTransport.WEBSOCKET -> listOfNotNull(
        stringResource(Res.string.browser_extension_approval_websocket),
        stringResource(Res.string.browser_extension_approval_unidentified_extension)
            .takeIf { BrowserOrigin.namesNoExtension(session.origin) },
    )

    BrowserTransport.NATIVE_MESSAGING -> listOfNotNull(
        stringResource(Res.string.browser_extension_approval_unverified)
            .takeUnless { session.verifiedHost },
    )
}
