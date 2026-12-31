package com.mahdiwafy.keyvault.feature.auth.bitwarden

import com.mahdiwafy.keyvault.common.util.flow.persistingStateIn
import com.mahdiwafy.keyvault.feature.auth.common.TextFieldModel
import com.mahdiwafy.keyvault.feature.auth.common.Validated
import com.mahdiwafy.keyvault.feature.auth.common.modelFlow
import com.mahdiwafy.keyvault.feature.auth.common.textFieldHandle
import com.mahdiwafy.keyvault.feature.auth.common.util.REGEX_US_ASCII
import com.mahdiwafy.keyvault.feature.confirmation.ConfirmationRouteFactory
import com.mahdiwafy.keyvault.feature.editor.BoundRow
import com.mahdiwafy.keyvault.feature.editor.RepeatableRows
import com.mahdiwafy.keyvault.feature.editor.RowActions
import com.mahdiwafy.keyvault.feature.editor.RowFactory
import com.mahdiwafy.keyvault.feature.editor.RowType
import com.mahdiwafy.keyvault.feature.editor.buildAddRowActions
import com.mahdiwafy.keyvault.feature.editor.repeatableRows
import com.mahdiwafy.keyvault.feature.navigation.state.RememberStateFlowScope
import com.mahdiwafy.keyvault.feature.navigation.state.translate
import com.mahdiwafy.keyvault.provider.bitwarden.ServerHeader
import com.mahdiwafy.keyvault.res.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOf

class HttpHeaderRowFactory(private val readOnlyFlow: Flow<Boolean>) :
    RowFactory<LoginStateItem.HttpHeader, ServerHeader> {
    override val type: String = "header"

    override fun RememberStateFlowScope.release(key: String) {
        clearPersistedFlow("$key.label")
        clearPersistedFlow("$key.text")
    }

    override suspend fun RememberStateFlowScope.bind(
        key: String,
        initial: ServerHeader?,
    ): BoundRow<LoginStateItem.HttpHeader, ServerHeader> {
        val labelHandle = textFieldHandle(
            key = "$key.label",
            initial = initial?.key.orEmpty(),
        )
        val labelFlow = labelHandle.modelFlow(translate(Res.string.addaccount_http_header_key_label)) { label ->
            if (label.isBlank()) {
                Validated.Failure(label, translate(Res.string.error_must_not_be_blank))
            } else {
                Validated.Success(label)
            }
        }.readOnly(readOnlyFlow)

        val textHandle = textFieldHandle(
            key = "$key.text",
            initial = initial?.value.orEmpty(),
        )
        val textFlow = textHandle.modelFlow(translate(Res.string.addaccount_http_header_value_label)) { text ->
            if (!REGEX_US_ASCII.matches(text)) {
                Validated.Failure(text, translate(Res.string.error_must_contain_only_us_ascii_chars))
            } else {
                Validated.Success(text)
            }
        }.readOnly(readOnlyFlow)

        val stateFlow = combine(
            labelFlow,
            textFlow,
        ) { labelField, textField ->
            LoginStateItem.HttpHeader.State(
                label = labelField,
                text = textField,
            )
        }
            .persistingStateIn(
                scope = screenScope,
                started = SharingStarted.Lazily,
            )
        val item = LoginStateItem.HttpHeader(
            id = key,
            state = stateFlow,
        )
        return BoundRow(item) {
            ServerHeader(key = labelHandle.sink.value.text, value = textHandle.sink.value.text)
        }
    }
}

internal suspend fun <T, Argument> RememberStateFlowScope.headerRows(
    scope: String,
    initial: List<Argument>,
    initialType: (Argument) -> String,
    confirmationRouteFactory: ConfirmationRouteFactory,
    factories: List<RowFactory<T, Argument>>,
    afterList: suspend MutableList<LoginStateItem>.() -> Unit,
    extra: suspend RowActions<Argument>.() -> Flow<List<LoginStateItem>> = {
        flowOf(emptyList())
    },
): RepeatableRows<LoginStateItem, Argument> where T : LoginStateItem, T : LoginStateItem.HasOptions<T> = repeatableRows(
    scope = scope,
    actionPrefix = "login",
    initial = initial,
    initialType = initialType,
    factories = factories,
    confirmationRouteFactory = confirmationRouteFactory,
    decorate = { item, actions ->
        item.withOptions(item.options + actions)
    },
    afterList = afterList,
    extra = extra,
)

internal fun <Argument> RowActions<Argument>.addRowItem(
    scope: String,
    addText: String,
    typesFlow: Flow<List<RowType>>,
): Flow<List<LoginStateItem>> = buildAddRowActions(typesFlow, "login.add") { actions ->
    LoginStateItem.Add(id = "$scope.add", text = addText, actions = actions)
}

internal fun Flow<TextFieldModel>.readOnly(flow: Flow<Boolean>) = this
    .combine(flow) { textField, readOnly ->
        if (readOnly) {
            textField.copy(onChange = null)
        } else {
            textField
        }
    }
