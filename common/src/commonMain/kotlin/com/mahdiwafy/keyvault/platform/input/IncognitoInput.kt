package com.mahdiwafy.keyvault.platform.input

import androidx.compose.runtime.Composable

@Composable
expect fun IncognitoInput(
    content: @Composable () -> Unit,
)
