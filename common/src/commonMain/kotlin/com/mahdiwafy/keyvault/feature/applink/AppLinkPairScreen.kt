package com.mahdiwafy.keyvault.feature.applink

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import com.mahdiwafy.keyvault.common.model.getOrNull
import com.mahdiwafy.keyvault.feature.auth.keyvault.KeyVaultPairContent
import com.mahdiwafy.keyvault.feature.auth.keyvault.pairing.PairingMode
import com.mahdiwafy.keyvault.feature.auth.keyvault.pairing.PairingStep
import com.mahdiwafy.keyvault.feature.navigation.LocalNavigationController
import com.mahdiwafy.keyvault.feature.navigation.NavigationIntent
import com.mahdiwafy.keyvault.feature.qr.VaultQrScan
import com.mahdiwafy.keyvault.res.Res
import com.mahdiwafy.keyvault.res.app_link_link_another_device
import com.mahdiwafy.keyvault.res.app_link_link_device_title
import com.mahdiwafy.keyvault.res.app_link_premium_note
import org.jetbrains.compose.resources.stringResource

/**
 * Pairs this app with another one: this device [scan]s the code of the other one, or
 * shows its own. Once the devices are linked it celebrates, and closes when the user is
 * done.
 */
@Composable
fun AppLinkPairScreen(
    scan: Boolean,
    initial: VaultQrScan? = null,
) {
    val mode = if (scan) PairingMode.SCAN_CODE else PairingMode.SHOW_CODE
    val loadableState = produceAppLinkPairScreenState(mode)
    val step = loadableState.getOrNull()?.step
    LaunchedEffect(step, initial) {
        if (step is PairingStep.Scan) initial?.take()?.let(step.onCode)
    }
    val controller by rememberUpdatedState(LocalNavigationController.current)
    KeyVaultPairContent(
        loadableState = loadableState,
        title = stringResource(Res.string.app_link_link_device_title),
        premiumNote = stringResource(Res.string.app_link_premium_note),
        addAnotherTitle = stringResource(Res.string.app_link_link_another_device),
        onDone = {
            controller.queue(NavigationIntent.Pop)
        },
    )
}
