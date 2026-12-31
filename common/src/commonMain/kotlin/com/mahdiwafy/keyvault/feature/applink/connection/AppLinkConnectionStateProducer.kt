package com.mahdiwafy.keyvault.feature.applink.connection

import androidx.compose.runtime.Composable
import com.mahdiwafy.keyvault.common.io.effectTap
import com.mahdiwafy.keyvault.common.model.Loadable
import com.mahdiwafy.keyvault.common.usecase.GetAppLinkThisDevice
import com.mahdiwafy.keyvault.common.usecase.PutAppLinkNetwork
import com.mahdiwafy.keyvault.feature.auth.keyvault.keyvaultNetworkFlow
import com.mahdiwafy.keyvault.feature.navigation.state.RememberStateFlowScope
import com.mahdiwafy.keyvault.feature.navigation.state.navigatePopSelf
import com.mahdiwafy.keyvault.feature.navigation.state.produceScreenState
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import org.koin.compose.currentKoinScope

@Composable
fun produceAppLinkConnectionScreenState(): Loadable<AppLinkConnectionState> = with(currentKoinScope()) {
    val getAppLinkThisDevice = get<GetAppLinkThisDevice>()
    val putAppLinkNetwork = get<PutAppLinkNetwork>()
    produceScreenState(
        initial = Loadable.Loading,
        key = "app_link_connection",
        args = arrayOf(
            getAppLinkThisDevice,
            putAppLinkNetwork,
        ),
    ) {
        appLinkConnectionStateProducer(
            getAppLinkThisDevice = getAppLinkThisDevice,
            putAppLinkNetwork = putAppLinkNetwork,
        )
    }
}

/**
 * The network settings of this device, filled in with the saved ones. They apply to the
 * link if there is one, and to the next one otherwise.
 */
suspend fun RememberStateFlowScope.appLinkConnectionStateProducer(
    getAppLinkThisDevice: GetAppLinkThisDevice,
    putAppLinkNetwork: PutAppLinkNetwork,
): Flow<Loadable<AppLinkConnectionState>> {
    val saveExecutor = screenExecutor()

    val storedNetworkFlow = getAppLinkThisDevice()
        .map { it.network }
        .distinctUntilChanged()
    val networkFlow = keyvaultNetworkFlow(
        initial = storedNetworkFlow.first(),
    )
    return combine(
        networkFlow,
        storedNetworkFlow,
        saveExecutor.isExecutingFlow,
    ) { network, storedNetwork, isSaving ->
        val onSave = network.networkOrNull()
            ?.takeIf { it != storedNetwork && !isSaving }
            ?.let { newNetwork ->
                // lambda
                {
                    val io = putAppLinkNetwork(newNetwork)
                        .effectTap { navigatePopSelf() }
                    saveExecutor.execute(io)
                    Unit
                }
            }
        val state = AppLinkConnectionState(
            network = network.state,
            onSave = onSave,
            isSaving = isSaving,
        )
        Loadable.Ok(state)
    }
}
