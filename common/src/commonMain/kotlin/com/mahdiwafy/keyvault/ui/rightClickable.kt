package com.mahdiwafy.keyvault.ui

import androidx.compose.ui.Modifier

expect fun Modifier.rightClickable(
    onClick: (() -> Unit)?,
): Modifier
