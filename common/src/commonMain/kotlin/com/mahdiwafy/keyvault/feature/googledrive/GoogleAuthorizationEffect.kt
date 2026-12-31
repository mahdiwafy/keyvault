package com.mahdiwafy.keyvault.feature.googledrive

import androidx.compose.runtime.Composable
import com.mahdiwafy.keyvault.common.service.googledrive.GoogleAuthorizationPrompt

/**
 * Hands the [prompt] over to the browser or to the sign-in of the platform,
 * and completes it with the result. On Apple platforms, the SwiftUI layer
 * drives the prompt instead.
 */
@Composable
internal expect fun GoogleAuthorizationEffect(
    prompt: GoogleAuthorizationPrompt,
)
