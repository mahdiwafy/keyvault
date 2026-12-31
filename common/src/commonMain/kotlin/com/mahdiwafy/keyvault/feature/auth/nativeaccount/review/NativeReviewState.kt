package com.mahdiwafy.keyvault.feature.auth.nativeaccount.review

import com.mahdiwafy.keyvault.common.usecase.DateFormatter
import com.mahdiwafy.keyvault.feature.nativeaccount.model.FieldPath
import com.mahdiwafy.keyvault.feature.nativeaccount.model.Id
import com.mahdiwafy.keyvault.provider.nativeaccount.keep.NativeExcluded
import com.mahdiwafy.keyvault.provider.nativeaccount.people.NativePerson
import com.mahdiwafy.keyvault.provider.nativeaccount.save.NativeConflict
import org.jetbrains.compose.resources.StringResource

internal sealed interface NativeReviewState {
    data object Loading : NativeReviewState

    class Failed(
        val message: StringResource,
        val retry: () -> Unit,
    ) : NativeReviewState

    class Conflicts(
        val fields: List<NativeConflict>,
        val people: Map<Id, NativePerson>,
        val names: Map<Id, String>,
        val folders: Map<String, String> = emptyMap(),
        val refresh: () -> Unit,
        val dates: DateFormatter,
        val resolve: ((NativeConflict, Id) -> Unit)?,
    ) : NativeReviewState

    data class Excluded(
        val changes: List<NativeExcluded>,
        val dates: DateFormatter,
        val expanded: Id?,
        val folders: Map<String, String> = emptyMap(),
        val values: Map<FieldPath, String> = emptyMap(),
        val loading: Boolean = false,
        val failure: Failed? = null,
        val toggle: (NativeExcluded) -> Unit,
    ) : NativeReviewState
}
