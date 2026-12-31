package com.mahdiwafy.keyvault.wear.feature.attachmentpreview

import androidx.compose.runtime.Composable
import com.mahdiwafy.keyvault.feature.attachmentpreview.AttachmentPreviewRoute
import com.mahdiwafy.keyvault.feature.navigation.Route

data class WearAttachmentPreviewRoute(
    val args: AttachmentPreviewRoute.Args,
) : Route {
    @Composable
    override fun Content() {
        WearAttachmentPreviewScreen(args = args)
    }
}
