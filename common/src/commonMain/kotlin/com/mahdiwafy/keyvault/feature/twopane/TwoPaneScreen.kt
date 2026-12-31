package com.mahdiwafy.keyvault.feature.twopane

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.ZeroCornerSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.mahdiwafy.keyvault.platform.leDisplayCutout
import com.mahdiwafy.keyvault.platform.leNavigationBars
import com.mahdiwafy.keyvault.platform.leStatusBars
import com.mahdiwafy.keyvault.platform.leSystemBars
import com.mahdiwafy.keyvault.ui.surface.LocalSurfaceElevation
import com.mahdiwafy.keyvault.ui.surface.ProvideSurfaceColor
import com.mahdiwafy.keyvault.ui.surface.ReportSurfaceColor
import com.mahdiwafy.keyvault.ui.surface.splitLow
import com.mahdiwafy.keyvault.ui.surface.surfaceElevationColor
import com.mahdiwafy.keyvault.ui.theme.Dimens
import com.mahdiwafy.keyvault.ui.theme.GlobalExpressive
import com.mahdiwafy.keyvault.ui.theme.horizontalPaddingHalf

@Composable
fun TwoPaneScreen(
    modifier: Modifier = Modifier,
    header: @Composable ColumnScope.(Modifier) -> Unit,
    detail: @Composable TwoPaneScaffoldScope.(Modifier) -> Unit,
    content: @Composable TwoPaneScaffoldScope.(Modifier, Boolean) -> Unit,
) {
    TwoPaneScaffold(
        modifier = modifier,
        masterPaneMinWidth = 280.dp,
        detailPaneMinWidth = 180.dp,
        detailPaneMaxWidth = 320.dp,
        ratio = 0.4f,
    ) {
        val surfaceElevation = LocalSurfaceElevation.current

        val scope = this
        // In the tablet mode we "spill" the lower background color
        // between the detail and content panels.
        val color = kotlin.run {
            val elevation = if (tabletUi) {
                surfaceElevation.splitLow()
                    .to
            } else {
                surfaceElevation.to
            }
            surfaceElevationColor(elevation)
        }
        ProvideSurfaceColor(color) {
            ReportSurfaceColor()

            val detailIsVisible = this@TwoPaneScaffold.tabletUi
            val insetsModifier = if (detailIsVisible) {
                val insetsTop = WindowInsets.leSystemBars
                    .only(WindowInsetsSides.Top)
                val insetsEnd = WindowInsets.leStatusBars
                    .union(WindowInsets.leNavigationBars)
                    .union(WindowInsets.leDisplayCutout)
                    .only(WindowInsetsSides.End)
                Modifier
                    .windowInsetsPadding(insetsTop)
                    .windowInsetsPadding(insetsEnd)
            } else {
                Modifier
            }
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(color)
                    .then(insetsModifier),
            ) {
                if (detailIsVisible) {
                    header.invoke(this, Modifier)
                }
                Row(
                    modifier = Modifier
                        .fillMaxSize(),
                ) {
                    if (detailIsVisible) {
                        detail(
                            scope,
                            Modifier
                                .width(scope.masterPaneWidth),
                        )
                    }
                    val contentModifier = if (detailIsVisible) {
                        val shapeModifier = kotlin.run {
                            val shape = MaterialTheme.shapes.large
                                .copy(
                                    bottomStart = ZeroCornerSize,
                                    bottomEnd = ZeroCornerSize,
                                )
                            Modifier
                                .clip(shape)
                        }
                        val paddingModifier = Modifier
                            .padding(end = Dimens.horizontalPaddingHalf)
                        Modifier
                            .then(paddingModifier)
                            .then(shapeModifier)
                    } else {
                        Modifier
                    }
                    val detailSurfaceColor = surfaceElevationColor(surfaceElevation.to)
                    ProvideSurfaceColor(detailSurfaceColor) {
                        ReportSurfaceColor()

                        val isCompact = kotlin.run {
                            val curWidth = if (this@TwoPaneScaffold.tabletUi) {
                                this@TwoPaneScaffold.maxWidth - this@TwoPaneScaffold.masterPaneWidth
                            } else this@TwoPaneScaffold.maxWidth
                            curWidth <= 340.dp
                        }
                        val expressive = GlobalExpressive.current && !isCompact
                        CompositionLocalProvider(
                            GlobalExpressive provides expressive,
                        ) {
                            content(
                                scope,
                                contentModifier,
                                detailIsVisible,
                            )
                        }
                    }
                }
            }
        }
    }
}
