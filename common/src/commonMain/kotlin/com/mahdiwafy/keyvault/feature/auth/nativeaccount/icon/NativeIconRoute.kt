package com.mahdiwafy.keyvault.feature.auth.nativeaccount.icon

import androidx.compose.runtime.Composable
import com.mahdiwafy.keyvault.common.model.AccountId
import com.mahdiwafy.keyvault.feature.filepicker.FilePickerEffect
import com.mahdiwafy.keyvault.feature.navigation.DialogRoute

internal data class NativeIconRoute(val accountId: AccountId) : DialogRoute {
    @Composable
    override fun Content() {
        val state = produceNativeIconState(accountId) ?: return
        FilePickerEffect(state.picker)
        NativeIconScreen(state)
    }
}
