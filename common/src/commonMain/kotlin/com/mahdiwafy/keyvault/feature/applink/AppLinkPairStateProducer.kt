package com.mahdiwafy.keyvault.feature.applink

import androidx.compose.runtime.Composable
import com.mahdiwafy.keyvault.common.model.Loadable
import com.mahdiwafy.keyvault.common.usecase.ConfirmAccessByPasswordUseCase
import com.mahdiwafy.keyvault.common.usecase.GetAppLinkThisDevice
import com.mahdiwafy.keyvault.common.usecase.GetPurchased
import com.mahdiwafy.keyvault.feature.auth.keyvault.KeyVaultPairState
import com.mahdiwafy.keyvault.feature.auth.keyvault.KeyVaultPairingIdentity
import com.mahdiwafy.keyvault.feature.auth.keyvault.keyvaultAuthorityPasswordPrompt
import com.mahdiwafy.keyvault.feature.auth.keyvault.keyvaultPairStateProducer
import com.mahdiwafy.keyvault.feature.auth.keyvault.pairing.AppLinkPairingLauncher
import com.mahdiwafy.keyvault.feature.auth.keyvault.pairing.PairingMode
import com.mahdiwafy.keyvault.feature.confirmation.ConfirmationRouteFactory
import com.mahdiwafy.keyvault.feature.navigation.state.RememberStateFlowScope
import com.mahdiwafy.keyvault.feature.navigation.state.produceScreenState
import com.mahdiwafy.keyvault.provider.keyvault.enroll.KeyVaultEnrollmentCoordinator
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.koin.compose.currentKoinScope

@Composable
fun produceAppLinkPairScreenState(
    mode: PairingMode,
): Loadable<KeyVaultPairState> = with(currentKoinScope()) {
    val coordinator = get<KeyVaultEnrollmentCoordinator>()
    val getAppLinkThisDevice = get<GetAppLinkThisDevice>()
    val getPurchased = get<GetPurchased>()
    val confirmationRouteFactory = get<ConfirmationRouteFactory>()
    val confirmAccessByPassword = get<ConfirmAccessByPasswordUseCase>()
    produceScreenState(
        initial = Loadable.Loading,
        key = "app_link_pair:$mode",
        args = arrayOf(
            mode,
            coordinator,
            getAppLinkThisDevice,
            getPurchased,
            confirmationRouteFactory,
            confirmAccessByPassword,
        ),
    ) {
        appLinkPairStateProducer(
            mode = mode,
            coordinator = coordinator,
            getAppLinkThisDevice = getAppLinkThisDevice,
            getPurchased = getPurchased,
            confirmationRouteFactory = confirmationRouteFactory,
            confirmAccessByPassword = confirmAccessByPassword,
        )
    }
}

/**
 * Pairs this app with the app on another device, as this device of the linked devices
 * screen: a linked app admits the other one, see
 * [KeyVaultEnrollmentCoordinator.pairApp]. This device shows or scans a code, as the
 * [mode] says. Linking needs a purchase or a self-hosted relay, and each pairing the master password.
 */
// The dependencies of the screen.
@Suppress("LongParameterList")
fun RememberStateFlowScope.appLinkPairStateProducer(
    mode: PairingMode,
    coordinator: KeyVaultEnrollmentCoordinator,
    getAppLinkThisDevice: GetAppLinkThisDevice,
    getPurchased: GetPurchased,
    confirmationRouteFactory: ConfirmationRouteFactory,
    confirmAccessByPassword: ConfirmAccessByPasswordUseCase,
): Flow<Loadable<KeyVaultPairState>> {
    // Both who this device pairs as and whether it may pair read this device.
    val thisDeviceFlow = getAppLinkThisDevice()
        .shareInScreenScope()
    return keyvaultPairStateProducer(
        mode = mode,
        pairingLauncher = AppLinkPairingLauncher(coordinator),
        password = keyvaultAuthorityPasswordPrompt(confirmationRouteFactory, confirmAccessByPassword),
        getIdentity = {
            thisDeviceFlow
                .map { device ->
                    KeyVaultPairingIdentity(
                        label = device.label,
                        network = device.network,
                    )
                }
        },
        getCanPair = {
            appLinkCanLinkFlow(getPurchased, thisDeviceFlow)
        },
    )
}
