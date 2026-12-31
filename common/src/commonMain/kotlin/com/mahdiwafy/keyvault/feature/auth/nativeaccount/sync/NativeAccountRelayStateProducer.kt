package com.mahdiwafy.keyvault.feature.auth.nativeaccount.sync

import androidx.compose.runtime.Composable
import com.mahdiwafy.keyvault.common.io.ioEffect
import com.mahdiwafy.keyvault.common.model.Loadable
import com.mahdiwafy.keyvault.common.service.database.vault.VaultDatabaseManager
import com.mahdiwafy.keyvault.common.usecase.GetAppLinkThisDevice
import com.mahdiwafy.keyvault.core.store.bitwarden.NativeAccountToken
import com.mahdiwafy.keyvault.core.store.bitwarden.P2pNetwork
import com.mahdiwafy.keyvault.feature.auth.keyvault.translateKeyVaultRelayName
import com.mahdiwafy.keyvault.feature.auth.nativeaccount.nativeTokenFlow
import com.mahdiwafy.keyvault.feature.navigation.state.RememberStateFlowScope
import com.mahdiwafy.keyvault.feature.navigation.state.TranslatorScope
import com.mahdiwafy.keyvault.feature.navigation.state.navigatePopSelf
import com.mahdiwafy.keyvault.feature.navigation.state.onClick
import com.mahdiwafy.keyvault.feature.navigation.state.produceScreenState
import com.mahdiwafy.keyvault.provider.nativeaccount.link.NativeRelayStorage
import com.mahdiwafy.keyvault.provider.nativeaccount.link.relayNetwork
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import org.koin.compose.currentKoinScope

@Composable
internal fun produceNativeAccountRelayState(accountId: String): Loadable<NativeAccountRelayState> {
    val scope = currentKoinScope()
    val db = scope.get<VaultDatabaseManager>()
    val storage = scope.get<NativeRelayStorage>()
    val device = scope.get<GetAppLinkThisDevice>()
    return produceScreenState(
        initial = Loadable.Loading,
        key = "native_account_relay:$accountId",
        args = arrayOf(accountId, db, storage, device),
    ) {
        val token = db.nativeTokenFlow(accountId).first() ?: return@produceScreenState flowOf(Loadable.Loading)
        nativeAccountRelayStateProducer(token.relayNetwork(), device) { network ->
            check(storage.set(accountId, network))
        }
    }
}

@Composable
internal fun produceDraftRelayState(
    initial: () -> P2pNetwork,
    onSave: (P2pNetwork) -> Unit,
): Loadable<NativeAccountRelayState> {
    val device = currentKoinScope().get<GetAppLinkThisDevice>()
    return produceScreenState(
        initial = Loadable.Loading,
        key = "native_account_add_relay",
        args = arrayOf(initial, onSave, device),
    ) {
        nativeAccountRelayStateProducer(initial(), device) { network -> onSave(network) }
    }
}

internal fun RememberStateFlowScope.nativeAccountRelayStateProducer(
    initial: P2pNetwork,
    device: GetAppLinkThisDevice,
    save: suspend (P2pNetwork) -> Unit,
): Flow<Loadable<NativeAccountRelayState>> {
    val executor = screenExecutor()
    return combine(nativeRelayFlow(initial), executor.isExecutingFlow) { relay, saving ->
        val network = relay.networkOrNull()
        val onSave: (() -> Unit)? = if (network != null && network != initial && !saving) {
            {
                executor.execute(
                    ioEffect {
                        save(network)
                        navigatePopSelf()
                    },
                )
            }
        } else {
            null
        }
        Loadable.Ok(
            NativeAccountRelayState(
                network = relay.state,
                onCopyRelay = onClick { relay.state.copyRelayFrom(device) }.takeUnless { saving },
                onSave = onSave,
            ),
        )
    }
}

internal suspend fun TranslatorScope.nativeRelayName(token: NativeAccountToken): String =
    translateKeyVaultRelayName(token.relayNetwork())
