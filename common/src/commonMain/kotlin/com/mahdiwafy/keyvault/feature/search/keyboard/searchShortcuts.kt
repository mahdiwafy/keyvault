package com.mahdiwafy.keyvault.feature.search.keyboard

import com.mahdiwafy.keyvault.common.model.GlobalShortcutKey
import com.mahdiwafy.keyvault.feature.navigation.keyboard.KeyShortcut
import com.mahdiwafy.keyvault.feature.navigation.keyboard.interceptKeyEvents
import com.mahdiwafy.keyvault.feature.navigation.state.RememberStateFlowScope
import com.mahdiwafy.keyvault.feature.search.search.SearchQueryHandle
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map

fun RememberStateFlowScope.searchQueryShortcuts(
    searchQueryHandle: SearchQueryHandle,
) = searchQueryShortcuts(
    clearField = {
        searchQueryHandle.setText("")
    },
    focusField = {
        searchQueryHandle.focusSink.emit(Unit)
    },
)

fun RememberStateFlowScope.searchQueryShortcuts(
    clearField: () -> Unit,
    focusField: () -> Unit,
) {
    interceptKeyEvents(
        // Ctrl+Alt+F: Focus search field
        KeyShortcut(
            key = GlobalShortcutKey.F,
            isCtrlPressed = true,
            isAltPressed = true,
        ) to flowOf(true)
            .map { enabled ->
                if (enabled) {
                    // lambda
                    {
                        clearField()
                        focusField()
                    }
                } else {
                    null
                }
            },
    )
}
