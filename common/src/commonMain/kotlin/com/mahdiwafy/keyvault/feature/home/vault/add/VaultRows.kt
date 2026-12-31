package com.mahdiwafy.keyvault.feature.home.vault.add

import com.mahdiwafy.keyvault.common.model.DSecret
import com.mahdiwafy.keyvault.common.model.map
import com.mahdiwafy.keyvault.feature.confirmation.ConfirmationRouteFactory
import com.mahdiwafy.keyvault.feature.editor.RepeatableRows
import com.mahdiwafy.keyvault.feature.editor.RowActions
import com.mahdiwafy.keyvault.feature.editor.RowFactory
import com.mahdiwafy.keyvault.feature.editor.RowType
import com.mahdiwafy.keyvault.feature.editor.buildAddRowActions
import com.mahdiwafy.keyvault.feature.editor.buildEditorActions
import com.mahdiwafy.keyvault.feature.editor.model.EditorItem
import com.mahdiwafy.keyvault.feature.editor.repeatableRows
import com.mahdiwafy.keyvault.feature.home.vault.link.CipherLinkPickerResult
import com.mahdiwafy.keyvault.feature.home.vault.link.CipherLinkPickerRoute
import com.mahdiwafy.keyvault.feature.navigation.NavigationIntent
import com.mahdiwafy.keyvault.feature.navigation.registerRouteResultReceiver
import com.mahdiwafy.keyvault.feature.navigation.state.RememberStateFlowScope
import com.mahdiwafy.keyvault.feature.navigation.state.TranslatorScope
import com.mahdiwafy.keyvault.feature.navigation.state.translate
import com.mahdiwafy.keyvault.presentation.editor.EditorAction
import com.mahdiwafy.keyvault.presentation.editor.EditorActionIcon
import com.mahdiwafy.keyvault.res.*
import com.mahdiwafy.keyvault.ui.icons.icon
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map

internal suspend fun <T, Argument> RememberStateFlowScope.vaultRows(
    section: VaultRowDefinition<Argument>,
    initial: List<Argument>,
    initialType: (Argument) -> String,
    baselineSize: Int? = null,
    confirmationRouteFactory: ConfirmationRouteFactory,
    factories: List<RowFactory<T, Argument>>,
    afterList: suspend MutableList<EditorItem>.() -> Unit,
    extra: suspend RowActions<Argument>.() -> Flow<List<EditorItem>> = {
        flowOf(emptyList())
    },
): RepeatableRows<EditorItem, Argument> where T : EditorItem, T : EditorItem.HasOptions<T> = repeatableRows(
    scope = section.id,
    actionPrefix = "addItem",
    initial = initial,
    initialType = initialType,
    elementId = section.elementId,
    keyByElementId = section.keyed,
    baselineSize = baselineSize ?: initial.size,
    factories = factories,
    confirmationRouteFactory = confirmationRouteFactory,
    decorate = { item, actions ->
        item.withOptions((item.options + actions).toImmutableList())
    },
    afterList = afterList,
    extra = extra,
)

/**
 * Unlike the other lists, a link can not start out empty: the user has to
 * pick the cipher to link to first, so the add item opens the picker
 * instead of appending a blank entry.
 */
internal fun RowActions<DSecret.Link>.cipherLinkAddItem(
    scope: RememberStateFlowScope,
    accountIdFlow: Flow<String?>,
    excludedCipherId: String?,
): Flow<List<EditorItem>> {
    val rowActions = this
    return accountIdFlow
        .map { accountId ->
            if (accountId == null) {
                return@map emptyList() // hide add item
            }

            val actions = buildEditorActions {
                this += EditorAction(
                    id = "addItem.link.add",
                    icon = EditorActionIcon.Link,
                    title = scope.translate(Res.string.cipher_link_picker_action),
                    onClick = {
                        val pickerRoute = CipherLinkPickerRoute(
                            args = CipherLinkPickerRoute.Args(
                                accountId = accountId,
                                excludedCipherId = excludedCipherId,
                            ),
                        )
                        val route = with(scope) {
                            registerRouteResultReceiver(pickerRoute) { result ->
                                if (result is CipherLinkPickerResult.Confirm) {
                                    rowActions.add(
                                        type = "link",
                                        arg = DSecret.Link(
                                            remoteCipherId = result.link.remoteCipherId,
                                        ),
                                    )
                                }
                            }
                        }
                        scope.navigate(NavigationIntent.NavigateToRoute(route))
                    },
                )
            }
            listOf(
                EditorItem.AddRow(
                    id = "link.add",
                    text = scope.translate(Res.string.list_add),
                    actions = actions,
                ),
            )
        }
}

internal fun <Argument> RowActions<Argument>.addRowItem(
    translator: TranslatorScope,
    scope: String,
    typesFlow: Flow<List<RowType>>,
): Flow<List<EditorItem>> = buildAddRowActions(typesFlow, "addItem.$scope.add") { actions ->
    EditorItem.AddRow(id = "$scope.add", text = translator.translate(Res.string.list_add), actions = actions)
}
