package com.mahdiwafy.keyvault.feature.gpgagent.history

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.runtime.Composable
import com.mahdiwafy.keyvault.common.io.launchIn
import com.mahdiwafy.keyvault.common.model.DGpgUsageHistory
import com.mahdiwafy.keyvault.common.model.DSecret
import com.mahdiwafy.keyvault.common.model.GpgUsageHistoryMode
import com.mahdiwafy.keyvault.common.model.GpgUsageHistoryRequestType
import com.mahdiwafy.keyvault.common.model.GpgUsageHistoryResponseType
import com.mahdiwafy.keyvault.common.model.Loadable
import com.mahdiwafy.keyvault.common.model.getShapeState
import com.mahdiwafy.keyvault.common.usecase.DateFormatter
import com.mahdiwafy.keyvault.common.usecase.GetCiphers
import com.mahdiwafy.keyvault.common.usecase.GetGpgUsageHistory
import com.mahdiwafy.keyvault.common.usecase.RemoveGpgUsageHistory
import com.mahdiwafy.keyvault.feature.agent.decodeAgentUsageHistoryCallerInfo
import com.mahdiwafy.keyvault.feature.agent.history.AgentHistoryDetails
import com.mahdiwafy.keyvault.feature.agent.history.navigateToAgentHistoryDetails
import com.mahdiwafy.keyvault.feature.confirmation.ConfirmationRouteFactory
import com.mahdiwafy.keyvault.feature.confirmation.createConfirmationDialogIntent
import com.mahdiwafy.keyvault.feature.decorator.ItemDecoratorDate
import com.mahdiwafy.keyvault.feature.decorator.forEachWithDecorUniqueSectionsOnly
import com.mahdiwafy.keyvault.feature.localization.wrap
import com.mahdiwafy.keyvault.feature.navigation.state.RememberStateFlowScope
import com.mahdiwafy.keyvault.feature.navigation.state.TranslatorScope
import com.mahdiwafy.keyvault.feature.navigation.state.onClick
import com.mahdiwafy.keyvault.feature.navigation.state.produceScreenState
import com.mahdiwafy.keyvault.feature.search.search.mapListShape
import com.mahdiwafy.keyvault.res.*
import com.mahdiwafy.keyvault.res.Res
import com.mahdiwafy.keyvault.ui.FlatItemAction
import com.mahdiwafy.keyvault.ui.icons.icon
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.serialization.json.Json
import org.koin.compose.currentKoinScope

@Composable
fun produceGpgAgentHistoryState(
    cipherId: String?,
) = with(currentKoinScope()) {
    produceGpgAgentHistoryState(
        cipherId = cipherId,
        getGpgUsageHistory = get(),
        removeGpgUsageHistory = get(),
        getCiphers = get(),
        dateFormatter = get(),
        confirmationRouteFactory = get(),
        json = get(),
    )
}

@Composable
fun produceGpgAgentHistoryState(
    cipherId: String?,
    getGpgUsageHistory: GetGpgUsageHistory,
    removeGpgUsageHistory: RemoveGpgUsageHistory,
    getCiphers: GetCiphers,
    dateFormatter: DateFormatter,
    confirmationRouteFactory: ConfirmationRouteFactory,
    json: Json,
): Loadable<GpgAgentHistoryState> = produceScreenState(
    key = cipherId
        ?.let { "gpg_agent_history.$it" }
        ?: "gpg_agent_history",
    initial = Loadable.Loading,
    args = arrayOf(
        cipherId,
        getGpgUsageHistory,
        removeGpgUsageHistory,
        getCiphers,
        dateFormatter,
        confirmationRouteFactory,
        json,
    ),
) {
    gpgAgentHistoryStateProducer(
        cipherId = cipherId,
        getGpgUsageHistory = getGpgUsageHistory,
        removeGpgUsageHistory = removeGpgUsageHistory,
        getCiphers = getCiphers,
        dateFormatter = dateFormatter,
        confirmationRouteFactory = confirmationRouteFactory,
        json = json,
    )
}

// Keep the state flows and their session-scoped callbacks in one lifecycle scope.
@Suppress("LongMethod")
suspend fun RememberStateFlowScope.gpgAgentHistoryStateProducer(
    cipherId: String?,
    getGpgUsageHistory: GetGpgUsageHistory,
    removeGpgUsageHistory: RemoveGpgUsageHistory,
    getCiphers: GetCiphers,
    dateFormatter: DateFormatter,
    confirmationRouteFactory: ConfirmationRouteFactory,
    json: Json,
): Flow<Loadable<GpgAgentHistoryState>> {
    val mode = cipherId
        ?.let(GpgUsageHistoryMode::Cipher)
        ?: GpgUsageHistoryMode.Recent
    val historyFlow = getGpgUsageHistory(mode)
        .shareInScreenScope()
    val ciphersFlow = getCiphers()
        .shareInScreenScope()

    suspend fun onDeleteAll() {
        val intent = createConfirmationDialogIntent(
            confirmationRouteFactory = confirmationRouteFactory,
            icon = icon(Icons.Outlined.Delete),
            title = translate(
                Res.string.agent_history_clear_history_confirmation_title,
                translate(Res.string.protocol_gpg),
            ),
            message = translate(
                Res.string.agent_history_clear_history_confirmation_text,
                translate(Res.string.protocol_gpg),
            ),
        ) {
            removeGpgUsageHistory()
                .launchIn(appScope)
        }
        navigate(intent)
    }

    val optionsFlow = historyFlow
        .map { history ->
            if (cipherId != null || history.isEmpty()) {
                persistentListOf()
            } else {
                persistentListOf(
                    FlatItemAction(
                        leading = icon(Icons.Outlined.Delete),
                        title = Res.string.agent_history_clear_history_title.wrap(),
                        onClick = onClick {
                            onDeleteAll()
                        },
                    ),
                )
            }
        }
        .distinctUntilChanged()

    val subtitleFlow = ciphersFlow
        .map { ciphers ->
            cipherId
                ?.let { id ->
                    ciphers.firstOrNull { it.id == id }
                }
                ?.name
        }
        .distinctUntilChanged()

    val itemsFlow = combine(
        historyFlow,
        ciphersFlow,
    ) { history, ciphers ->
        val ciphersById = ciphers.associateBy { it.id }
        val values = history
            .sortedByDescending { it.instant }
            .map { event ->
                toItem(
                    event = event,
                    ciphersById = ciphersById,
                    dateFormatter = dateFormatter,
                    json = json,
                    onClick = { navigateToAgentHistoryDetails(it) },
                )
            }

        val decorator = ItemDecoratorDate<GpgAgentHistoryItem, GpgAgentHistoryItem.Value>(
            dateFormatter = dateFormatter,
            selector = { it.createdAt },
            factory = { id, text ->
                GpgAgentHistoryItem.Section(
                    id = id,
                    text = text,
                )
            },
        )
        val out = mutableListOf<GpgAgentHistoryItem>()
        values.forEachWithDecorUniqueSectionsOnly(
            decorator = decorator,
            tag = "GpgAgentHistory",
            provideItemId = GpgAgentHistoryItem::id,
        ) { item ->
            out += item
        }

        out
            .mapListShape()
            .toImmutableList()
    }

    return combine(
        subtitleFlow,
        optionsFlow,
        itemsFlow,
    ) { subtitle, options, items ->
        val state = GpgAgentHistoryState(
            subtitle = subtitle,
            options = options,
            items = items,
        )
        Loadable.Ok(state)
    }
}

private suspend fun TranslatorScope.toItem(
    event: DGpgUsageHistory,
    ciphersById: Map<String, DSecret>,
    dateFormatter: DateFormatter,
    json: Json,
    onClick: (AgentHistoryDetails) -> Unit,
): GpgAgentHistoryItem.Value {
    val cipher = event.cipherId?.let(ciphersById::get)
    val requestText = title(event.request)
    val responseText = title(event.response)
    val callerInfo = decodeAgentUsageHistoryCallerInfo(
        caller = event.caller,
        json = json,
    )
    val callerText = callerInfo?.primaryLabel
        ?: translate(Res.string.agent_history_unknown_caller)

    val fingerprintText = event.fingerprint
        ?.takeIf { it.isNotBlank() }
    val keyText = when {
        cipher != null -> cipher.name
        event.request == GpgUsageHistoryRequestType.AGENT_LIST_KEYS -> null

        else -> translate(Res.string.agent_history_unknown_key)
    }
    val formattedDate = dateFormatter.formatDateTime(event.instant)
    val details = buildList {
        add(requestText)
        callerInfo?.secondaryLabel
            ?.let(::add)
        keyText
            ?.let(::add)
        fingerprintText
            ?.takeIf { it != keyText }
            ?.let(::add)
    }.joinToString(separator = " • ")

    val id = "gpg_history.${event.id.orEmpty()}"
    val historyDetails = gpgAgentHistoryDetails(
        id = id,
        event = event,
        cipher = cipher,
        requestText = requestText,
        responseText = responseText,
        formattedDate = formattedDate,
        json = json,
    )
    return GpgAgentHistoryItem.Value(
        id = id,
        caller = callerText,
        description = details,
        formattedDate = formattedDate,
        responseText = responseText,
        request = event.request,
        response = event.response,
        createdAt = event.instant,
        details = historyDetails,
        onClick = {
            onClick(historyDetails)
        },
    )
}

private suspend fun TranslatorScope.title(request: GpgUsageHistoryRequestType): String = when (request) {
    GpgUsageHistoryRequestType.AGENT_LIST_KEYS ->
        translate(Res.string.agent_history_request_list_keys)

    GpgUsageHistoryRequestType.AGENT_SIGN_HASH ->
        translate(Res.string.gpg_agent_history_request_sign_hash)

    GpgUsageHistoryRequestType.AGENT_DECRYPT ->
        translate(Res.string.gpg_agent_history_request_decrypt)

    GpgUsageHistoryRequestType.UNKNOWN ->
        translate(Res.string.cipher_type_unknown)
}

private suspend fun TranslatorScope.title(response: GpgUsageHistoryResponseType): String = when (response) {
    GpgUsageHistoryResponseType.SUCCESS ->
        translate(Res.string.agent_history_response_success)

    GpgUsageHistoryResponseType.USER_DENIED ->
        translate(Res.string.agent_history_response_user_denied)

    GpgUsageHistoryResponseType.KEY_NOT_FOUND ->
        translate(Res.string.agent_history_response_key_not_found)

    GpgUsageHistoryResponseType.VAULT_LOCKED ->
        translate(Res.string.agent_history_response_vault_locked)

    GpgUsageHistoryResponseType.UNSUPPORTED ->
        translate(Res.string.gpg_agent_history_response_unsupported)

    GpgUsageHistoryResponseType.FAILURE ->
        translate(Res.string.agent_history_response_failure)

    GpgUsageHistoryResponseType.UNKNOWN ->
        translate(Res.string.cipher_type_unknown)
}
