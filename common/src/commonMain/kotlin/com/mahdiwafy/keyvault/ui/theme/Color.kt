package com.mahdiwafy.keyvault.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import com.mahdiwafy.keyvault.common.model.ArgbColor

fun Color.combineAlpha(alpha: Float) = copy(alpha = this.alpha * alpha)

fun ArgbColor.toColor() = Color(argb)

fun Color.toArgbColor() = ArgbColor(toArgb())
