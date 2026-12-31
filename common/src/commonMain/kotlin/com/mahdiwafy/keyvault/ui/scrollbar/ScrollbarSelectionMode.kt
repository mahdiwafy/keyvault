package com.mahdiwafy.keyvault.ui.scrollbar

import androidx.compose.runtime.Composable
import com.mahdiwafy.keyvault.platform.CurrentPlatform
import com.mahdiwafy.keyvault.platform.Platform

/**
 * Scrollbar selection modes.
 */
enum class ScrollbarSelectionMode {
    /**
     * Enable selection in the whole scrollbar and thumb
     */
    Full,

    /**
     * Enable selection in the thumb
     */
    Thumb,

    /**
     * Disable selection
     */
    Disabled,
    ;

    companion object {
        @get:Composable
        val default: ScrollbarSelectionMode
            get() = when (CurrentPlatform) {
                is Platform.Desktop -> Full
                is Platform.Mobile -> Thumb
            }
    }
}
