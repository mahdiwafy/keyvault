package com.mahdiwafy.keyvault.feature.attachments

import androidx.compose.runtime.Composable
import com.mahdiwafy.keyvault.feature.navigation.Route
import com.mahdiwafy.keyvault.feature.navigation.RouteDescriptor

class AttachmentsRoute : Route {
    override val descriptor get() = RouteDescriptor.Downloads

    @Composable
    override fun Content() {
        AttachmentsScreen()
    }
}
