package com.mahdiwafy.keyvault.feature.auth.bitwarden.sso

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import com.mahdiwafy.keyvault.feature.navigation.LocalNavigationController
import com.mahdiwafy.keyvault.feature.navigation.NavigationIntent
import com.mahdiwafy.keyvault.res.*
import org.jetbrains.compose.resources.stringResource

@Composable
internal actual fun SsoBrowserEffect(prompt: SsoBrowserPrompt) {
    val controller = LocalNavigationController.current
    val success = stringResource(Res.string.sso_browser_success)
    LaunchedEffect(prompt) {
        prompt.drive {
            receiveSsoLoopback(prompt, success) { controller.queue(NavigationIntent.NavigateToBrowser(it)) }
        }
    }
}
