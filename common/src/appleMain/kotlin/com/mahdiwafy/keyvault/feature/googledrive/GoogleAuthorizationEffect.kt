package com.mahdiwafy.keyvault.feature.googledrive

import androidx.compose.runtime.Composable
import com.mahdiwafy.keyvault.common.service.googledrive.GoogleAuthorizationPrompt

/** Native Apple sign-in is hosted by SwiftUI and ASWebAuthenticationSession. */
@Composable
internal actual fun GoogleAuthorizationEffect(
    prompt: GoogleAuthorizationPrompt,
) = Unit
