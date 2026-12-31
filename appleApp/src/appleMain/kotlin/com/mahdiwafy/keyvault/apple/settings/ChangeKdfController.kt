package com.mahdiwafy.keyvault.apple.settings

import com.mahdiwafy.keyvault.apple.auth.MasterKdfHandlers
import com.mahdiwafy.keyvault.apple.auth.toMasterKdfHandlers
import com.mahdiwafy.keyvault.apple.auth.toMasterKdfSnapshot
import com.mahdiwafy.keyvault.apple.core.CoreContext
import com.mahdiwafy.keyvault.common.usecase.MeasureMasterKdfUseCase
import com.mahdiwafy.keyvault.common.usecase.WindowCoroutineScope
import com.mahdiwafy.keyvault.feature.changekdf.ChangeKdfState
import com.mahdiwafy.keyvault.feature.changekdf.changeKdfStateProducer

internal class ChangeKdfController(
    private val ctx: CoreContext,
) {
    fun makeChangeKdfSession(): ChangeKdfSession = ChangeKdfSession(
        ctx.subscribeHeadlessForm(
            name = "change_kdf",
            produce = {
                changeKdfStateProducer(
                    unlockUseCase = ctx.unlockUseCase,
                    measureMasterKdf = ctx.koin.get<MeasureMasterKdfUseCase>(),
                    windowCoroutineScope = ctx.koin.get<WindowCoroutineScope>(),
                )
            },
            present = { state -> snapshot(state) to actions(state) },
        ),
    )

    private fun actions(state: ChangeKdfState?) = ChangeKdfActions(
        setPassword = state?.password?.onChange,
        kdf = state?.kdf?.toMasterKdfHandlers() ?: MasterKdfHandlers(),
        submit = state?.onConfirm,
    )

    private fun snapshot(state: ChangeKdfState?): ChangeKdfSnapshot = if (state == null) {
        ChangeKdfSnapshot.empty
    } else {
        ChangeKdfSnapshot(
            loaded = true,
            password = state.password.text,
            passwordError = state.password.error,
            kdf = state.kdf.toMasterKdfSnapshot(),
            canConfirm = state.onConfirm != null,
            isLoading = state.isLoading,
        )
    }
}
