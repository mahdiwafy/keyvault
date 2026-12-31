package com.mahdiwafy.keyvault.feature.sshagent.bookmarks

import androidx.compose.runtime.Composable
import com.mahdiwafy.keyvault.feature.navigation.DialogRoute

/**
 * Explains how to include the generated SSH configuration of
 * bookmarked hosts, which the setting requires before it turns on.
 */
data class SshBookmarksIncludeRoute(
    /** The `Include` line to add to `~/.ssh/config`. */
    val include: String,
) : DialogRoute {
    @Composable
    override fun Content() {
        SshBookmarksIncludeScreen(
            include = include,
        )
    }
}
