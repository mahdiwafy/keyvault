package com.mahdiwafy.keyvault.keyvault.test

import com.mahdiwafy.keyvault.common.usecase.GetCheckPinPasswords
import com.mahdiwafy.keyvault.common.usecase.GetCheckPwnedPasswords
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

/** A [GetCheckPinPasswords] that always emits [value]. */
internal class TestGetCheckPinPasswords(
    private val value: Boolean,
) : GetCheckPinPasswords {
    override fun invoke(): Flow<Boolean> = flowOf(value)
}

/** A [GetCheckPwnedPasswords] with the check turned on. */
internal object TestGetCheckPwnedPasswords : GetCheckPwnedPasswords {
    override fun invoke(): Flow<Boolean> = flowOf(true)
}
