package com.mahdiwafy.keyvault.feature.feedback

import androidx.compose.runtime.Composable
import com.mahdiwafy.keyvault.feature.navigation.Route
import com.mahdiwafy.keyvault.feature.navigation.RouteDescriptor

object FeedbackRoute : Route {
    override val descriptor get() = RouteDescriptor.Feedback

    @Composable
    override fun Content() {
        FeedbackScreen()
    }
}
