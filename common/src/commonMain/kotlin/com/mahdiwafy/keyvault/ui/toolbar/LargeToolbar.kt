package com.mahdiwafy.keyvault.ui.toolbar

import androidx.compose.foundation.layout.RowScope
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.mahdiwafy.keyvault.platform.CurrentPlatform
import com.mahdiwafy.keyvault.platform.Platform
import com.mahdiwafy.keyvault.ui.toolbar.material.LargeTwoRowsToolbar
import com.mahdiwafy.keyvault.ui.toolbar.util.ToolbarColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LargeToolbar(
    title: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    navigationIcon: @Composable () -> Unit = {},
    actions: @Composable RowScope.() -> Unit = {},
    scrollBehavior: TopAppBarScrollBehavior? = null,
) {
    if (CurrentPlatform is Platform.Desktop) {
        SmallToolbar(
            title = title,
            modifier = modifier,
            navigationIcon = navigationIcon,
            actions = actions,
            scrollBehavior = scrollBehavior,
        )
        return
    }

    val containerColor = ToolbarColors.containerColor()
    val scrolledContainerColor = ToolbarColors.scrolledContainerColor(containerColor)
    LargeTwoRowsToolbar(
        title = title,
        modifier = modifier,
        navigationIcon = navigationIcon,
        colors = TopAppBarDefaults.topAppBarColors()
            .copy(
                containerColor = containerColor,
                scrolledContainerColor = scrolledContainerColor,
            ),
        actions = actions,
        scrollBehavior = scrollBehavior,
    )
}
