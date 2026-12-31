package com.mahdiwafy.keyvault.feature.attachmentpreview

import com.mahdiwafy.keyvault.feature.navigation.Route

interface AttachmentPreviewRouteFactory {
    fun create(
        args: AttachmentPreviewRoute.Args,
    ): Route
}

object AttachmentPreviewRouteFactoryDefault : AttachmentPreviewRouteFactory {
    override fun create(
        args: AttachmentPreviewRoute.Args,
    ): Route {
        return AttachmentPreviewRoute(
            args = args,
        )
    }
}
