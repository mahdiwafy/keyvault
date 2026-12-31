package com.mahdiwafy.keyvault.feature.auth.keepass.access

import androidx.compose.runtime.Composable
import com.mahdiwafy.keyvault.common.model.AccountId
import com.mahdiwafy.keyvault.feature.filepicker.FilePickerEffect
import com.mahdiwafy.keyvault.feature.navigation.DialogRoute

internal data class KeePassAccessRoute(val accountId: AccountId) : DialogRoute {
    @Composable
    override fun Content() {
        val state = produceKeePassAccessState(accountId) ?: return
        FilePickerEffect(state.filePickerIntents)
        KeePassAccessScreen(state)
    }
}
