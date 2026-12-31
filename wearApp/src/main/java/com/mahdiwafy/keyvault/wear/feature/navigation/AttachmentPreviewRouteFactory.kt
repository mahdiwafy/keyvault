package com.mahdiwafy.keyvault.wear.feature.navigation

import com.mahdiwafy.keyvault.feature.attachmentpreview.AttachmentPreviewRoute
import com.mahdiwafy.keyvault.feature.attachmentpreview.AttachmentPreviewRouteFactory
import com.mahdiwafy.keyvault.feature.navigation.Route
import com.mahdiwafy.keyvault.wear.feature.attachmentpreview.WearAttachmentPreviewRoute

object AttachmentPreviewRouteFactoryWear : AttachmentPreviewRouteFactory {
    override fun create(
        args: AttachmentPreviewRoute.Args,
    ): Route {
        return WearAttachmentPreviewRoute(
            args = args,
        )
    }
}
