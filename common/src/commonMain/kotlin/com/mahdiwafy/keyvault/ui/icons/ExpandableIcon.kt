package com.mahdiwafy.keyvault.ui.icons

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import com.mahdiwafy.keyvault.ui.MediumEmphasisAlpha
import com.mahdiwafy.keyvault.ui.theme.combineAlpha

@Composable
fun ExpandableIcon(
    modifier: Modifier = Modifier,
    tint: Color = LocalContentColor.current
        .combineAlpha(MediumEmphasisAlpha),
) {
    Icon(
        modifier = modifier
            .rotate(90f),
        imageVector = Icons.Outlined.ChevronRight,
        contentDescription = null,
        tint = tint,
    )
}
