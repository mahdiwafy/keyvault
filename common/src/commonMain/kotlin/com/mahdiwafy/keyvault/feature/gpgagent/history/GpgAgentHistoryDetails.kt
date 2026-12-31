package com.mahdiwafy.keyvault.feature.gpgagent.history

import com.mahdiwafy.keyvault.common.model.DGpgUsageHistory
import com.mahdiwafy.keyvault.common.model.DSecret
import com.mahdiwafy.keyvault.common.model.GpgUsageHistoryRequestType
import com.mahdiwafy.keyvault.common.model.GpgUsageHistoryResponseType
import com.mahdiwafy.keyvault.common.service.agent.MAX_AGENT_CALLER_NAME_LENGTH
import com.mahdiwafy.keyvault.common.service.agent.sanitizedAgentDisplayValue
import com.mahdiwafy.keyvault.feature.agent.history.AgentHistoryDetails
import com.mahdiwafy.keyvault.feature.agent.history.AgentHistoryDetailsIcon
import com.mahdiwafy.keyvault.feature.agent.history.AgentHistoryOutcome
import com.mahdiwafy.keyvault.feature.agent.history.agentHistoryCallerSection
import com.mahdiwafy.keyvault.feature.agent.history.agentHistoryFingerprintRow
import com.mahdiwafy.keyvault.feature.agent.history.agentHistoryReferenceRow
import com.mahdiwafy.keyvault.feature.agent.history.agentHistorySectionOrNull
import com.mahdiwafy.keyvault.feature.navigation.state.TranslatorScope
import com.mahdiwafy.keyvault.res.Res
import com.mahdiwafy.keyvault.res.*
import kotlinx.serialization.json.Json

internal suspend fun TranslatorScope.gpgAgentHistoryDetails(
    id: String,
    event: DGpgUsageHistory,
    cipher: DSecret?,
    requestText: String,
    responseText: String,
    formattedDate: String,
    json: Json,
): AgentHistoryDetails {
    val keygripRow = event.keygrip
        .sanitizedAgentDisplayValue(MAX_AGENT_CALLER_NAME_LENGTH)
        ?.let { keygrip ->
            AgentHistoryDetails.Row.Text(
                id = "key.keygrip",
                icon = AgentHistoryDetailsIcon.KEYGRIP,
                label = translate(Res.string.keygrip),
                value = keygrip,
                monospace = true,
            )
        }
    val keySection = agentHistorySectionOrNull(
        id = "key",
        title = translate(Res.string.agent_history_details_key),
        rows = listOf(
            agentHistoryReferenceRow(
                cipherId = event.cipherId,
                cipher = cipher,
                label = translate(Res.string.cipher_type_gpg_key),
            ),
            agentHistoryFingerprintRow(
                label = translate(Res.string.fingerprint),
                value = event.fingerprint
                    ?.takeIf { it.isNotBlank() }
                    ?: cipher?.gpgKey?.fingerprint,
            ),
            keygripRow,
        ),
    )
    val callerSection = agentHistoryCallerSection(
        caller = event.caller,
        json = json,
        fallback = translate(Res.string.agent_history_unknown_caller),
    )
    return AgentHistoryDetails(
        id = id,
        icon = when (event.request) {
            GpgUsageHistoryRequestType.AGENT_LIST_KEYS -> AgentHistoryDetailsIcon.LIST_KEYS
            GpgUsageHistoryRequestType.AGENT_SIGN_HASH -> AgentHistoryDetailsIcon.GPG_SIGN
            GpgUsageHistoryRequestType.AGENT_DECRYPT -> AgentHistoryDetailsIcon.GPG_DECRYPT
            GpgUsageHistoryRequestType.UNKNOWN -> AgentHistoryDetailsIcon.UNKNOWN
        },
        title = requestText,
        outcome = event.response.outcome(),
        outcomeText = responseText,
        formattedDate = formattedDate,
        sections = listOfNotNull(
            keySection,
            callerSection,
        ),
    )
}

internal fun GpgUsageHistoryResponseType.outcome() = when (this) {
    GpgUsageHistoryResponseType.SUCCESS -> AgentHistoryOutcome.SUCCESS
    GpgUsageHistoryResponseType.USER_DENIED,
    GpgUsageHistoryResponseType.KEY_NOT_FOUND,
    GpgUsageHistoryResponseType.VAULT_LOCKED,
    GpgUsageHistoryResponseType.UNSUPPORTED,
    GpgUsageHistoryResponseType.FAILURE,
    -> AgentHistoryOutcome.FAILURE

    GpgUsageHistoryResponseType.UNKNOWN -> AgentHistoryOutcome.NEUTRAL
}
