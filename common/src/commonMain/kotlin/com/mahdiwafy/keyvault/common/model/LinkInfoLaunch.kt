package com.mahdiwafy.keyvault.common.model

import androidx.compose.ui.graphics.painter.Painter

/**
 * @author Wafy
 */
sealed interface LinkInfoLaunch : LinkInfo {
    data class Allow(
        val apps: List<AppInfo>,
    ) : LinkInfoLaunch {
        data class AppInfo(
            val label: String,
            val icon: Painter? = null,
        )
    }

    data object Deny : LinkInfoLaunch
}
