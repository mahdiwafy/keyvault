package com.mahdiwafy.keyvault.feature.send.add

import androidx.compose.runtime.Composable
import com.mahdiwafy.keyvault.common.model.DSend
import com.mahdiwafy.keyvault.feature.filepicker.FilePickerResult
import com.mahdiwafy.keyvault.feature.navigation.Route

class SendAddRoute(
    val args: Args,
) : Route {
    data class Args(
        val type: DSend.Type,
        val behavior: Behavior = Behavior(),
        val name: String? = null,
        val text: String? = null,
        val selectedFile: FilePickerResult? = null,
        val initialValue: DSend? = null,
        val ownershipRo: Boolean = initialValue != null,
    ) {
        data class Behavior(
            val autoShowKeyboard: Boolean = true,
            val launchEditedCipher: Boolean = true,
        )
    }

    @Composable
    override fun Content() {
        SendAddScreen(
            args = args,
        )
    }
}
