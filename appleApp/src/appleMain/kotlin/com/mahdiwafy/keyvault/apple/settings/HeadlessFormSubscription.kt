package com.mahdiwafy.keyvault.apple.settings

import com.mahdiwafy.keyvault.apple.core.CoreContext
import com.mahdiwafy.keyvault.apple.core.KeyVaultCancellable
import com.mahdiwafy.keyvault.apple.core.collectOnMain
import com.mahdiwafy.keyvault.apple.core.completeOnPop
import com.mahdiwafy.keyvault.apple.core.newHeadlessStateFlowScope
import com.mahdiwafy.keyvault.apple.throttleLatest
import com.mahdiwafy.keyvault.common.model.Loadable
import com.mahdiwafy.keyvault.common.model.getOrNull
import com.mahdiwafy.keyvault.feature.navigation.state.RememberStateFlowScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * The subscription of a headless form session that completes when the producer pops
 * itself. [present] maps each state off the main thread; the result is published on it.
 */
internal fun <State : Any, Snapshot, Actions> CoreContext.subscribeHeadlessForm(
    name: String,
    produce: suspend RememberStateFlowScope.() -> Flow<Loadable<State>>,
    present: (State?) -> Pair<Snapshot, Actions>,
): (publish: (Snapshot, Actions) -> Unit, complete: () -> Unit) -> KeyVaultCancellable = { publish, complete ->
    launchObserver {
        koin.newHeadlessStateFlowScope(name, this, completeOnPop(scope, complete))
            .produce()
            .throttleLatest()
            .map { loadable -> present(loadable.getOrNull()) }
            .collectOnMain { (snapshot, actions) -> publish(snapshot, actions) }
    }
}
