package com.mahdiwafy.keyvault.ui.icons

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Email
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.mahdiwafy.keyvault.feature.favicon.GravatarUrl

@Composable
fun EmailIcon(
    modifier: Modifier = Modifier,
    gravatarUrl: GravatarUrl?,
) {
    AsyncIcon(
        imageModel = { gravatarUrl },
        modifier = modifier,
        contentDescription = "Email",
        errorImageVector = Icons.Outlined.Email,
    )
}
