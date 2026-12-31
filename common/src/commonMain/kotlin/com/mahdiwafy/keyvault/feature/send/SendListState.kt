package com.mahdiwafy.keyvault.feature.send

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.mutableStateOf
import arrow.optics.optics
import com.mahdiwafy.keyvault.common.model.DSend
import com.mahdiwafy.keyvault.feature.auth.common.TextFieldModel
import com.mahdiwafy.keyvault.feature.filepicker.FilePickerResult
import com.mahdiwafy.keyvault.feature.home.settings.accounts.model.AddAccountOption
import com.mahdiwafy.keyvault.feature.send.search.SendSortItem
import com.mahdiwafy.keyvault.feature.send.search.filter.SendFilterItem
import com.mahdiwafy.keyvault.ui.ContextItem
import com.mahdiwafy.keyvault.ui.FlatItemAction
import com.mahdiwafy.keyvault.ui.Selection
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow

@Immutable
@optics
data class SendListState(
    val revision: Int = 0,
    val query: TextFieldModel = TextFieldModel(text = ""),
    val filters: List<SendFilterItem> = emptyList(),
    val sort: List<SendSortItem> = emptyList(),
    val saveFilters: (() -> Unit)? = null,
    val clearFilters: (() -> Unit)? = null,
    val clearSort: (() -> Unit)? = null,
    val showKeyboard: Boolean = false,
    val primaryActions: ImmutableList<ContextItem> = persistentListOf(),
    val actions: List<FlatItemAction> = emptyList(),
    val onFileDrop: ((FilePickerResult) -> Unit)? = null,
    /** Whether an account can create a File send, regardless of the selection. */
    val canCreateFileSend: Boolean = false,
    val content: Content = Content.Skeleton,
    val sideEffects: SideEffects = SideEffects(),
) {
    companion object;

    sealed interface Content {
        companion object;

        data object Skeleton : Content

        @optics
        data class AddAccount(
            val onAddAccount: ((AddAccountOption) -> Unit)? = null,
        ) : Content {
            companion object
        }

        @optics
        data class Items(
            val revision: Revision = Revision(),
            val selection: Selection? = null,
            val list: List<SendItem> = emptyList(),
            val count: Int = 0,
            val onSelected: (String?) -> Unit = { },
            val onGoClick: (() -> Unit)? = null,
        ) : Content {
            companion object;

            @optics
            data class Revision(
                /**
                 * Current revision of the items; each revision you should scroll to
                 * the top of the list.
                 */
                val id: Int = 0,
                val firstVisibleItemIndex: Mutable<Int> = MutableImpl(0),
                val firstVisibleItemScrollOffset: Mutable<Int> = MutableImpl(0),
                val onScroll: (Int, Int) -> Unit = { _, _ -> },
            ) : Content {
                companion object;

                interface Mutable<T> {
                    val value: T
                }

                data class MutableImpl<T>(
                    override val value: T,
                ) : Mutable<T>
            }
        }
    }

    @Immutable
    @optics
    data class SideEffects(
        val showBiometricPromptFlow: Flow<DSend> = emptyFlow(),
    ) {
        companion object
    }
}
