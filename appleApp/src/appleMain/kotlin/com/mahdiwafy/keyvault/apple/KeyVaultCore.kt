package com.mahdiwafy.keyvault.apple

import com.mahdiwafy.keyvault.apple.account.KeyVaultAccountsCore
import com.mahdiwafy.keyvault.apple.add.KeyVaultAddItemCore
import com.mahdiwafy.keyvault.apple.agent.KeyVaultAgentsCore
import com.mahdiwafy.keyvault.apple.applink.KeyVaultAppLinkCore
import com.mahdiwafy.keyvault.apple.auth.KeyVaultAuthCore
import com.mahdiwafy.keyvault.apple.billing.KeyVaultBillingCore
import com.mahdiwafy.keyvault.apple.core.CoreControllers
import com.mahdiwafy.keyvault.apple.core.KeyVaultAppCore
import com.mahdiwafy.keyvault.apple.core.KeyVaultNavigationCore
import com.mahdiwafy.keyvault.apple.core.KeyVaultRuntime
import com.mahdiwafy.keyvault.apple.core.KeyVaultScenePhase
import com.mahdiwafy.keyvault.apple.dialog.KeyVaultDialogsCore
import com.mahdiwafy.keyvault.apple.generator.KeyVaultGeneratorCore
import com.mahdiwafy.keyvault.apple.lists.KeyVaultAutofillCore
import com.mahdiwafy.keyvault.apple.send.KeyVaultSendCore
import com.mahdiwafy.keyvault.apple.settings.KeyVaultSettingsCore
import com.mahdiwafy.keyvault.apple.vault.KeyVaultVaultCore
import com.mahdiwafy.keyvault.apple.watchtower.KeyVaultWatchtowerCore
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.conflate
import kotlinx.coroutines.flow.transform

/**
 * How long the bridge may coalesce successive snapshot emissions of one
 * observer. Echo latency is invisible to the user: the SwiftUI edit
 * buffers display text locally and only reconcile against snapshots on
 * revision changes, so bursts (fast typing) can be batched aggressively.
 */
internal val SNAPSHOT_THROTTLE = 48.milliseconds

/**
 * Emits the first value immediately, then at most one value per [period],
 * always ending with the latest upstream value. Bounds the K/N -> Swift
 * bridging and SwiftUI diffing work to ~20 snapshots/s per observer while
 * typing, without ever dropping the final state.
 */
internal fun <T> Flow<T>.throttleLatest(
    period: Duration = SNAPSHOT_THROTTLE,
): Flow<T> = conflate()
    .transform { value ->
        emit(value)
        delay(period)
    }

/**
 * Exposes shared KeyVault logic to native SwiftUI clients, one domain per property:
 * `core.vault.makeVaultListSession(...)`, `core.settings.observeSecuritySettings(...)`.
 */
class KeyVaultCore(runtime: KeyVaultRuntime, initialScenePhase: KeyVaultScenePhase) {
    constructor(runtime: KeyVaultRuntime) : this(runtime, KeyVaultScenePhase.ACTIVE)
    constructor() : this(KeyVaultRuntime.APP)

    private val controllers = CoreControllers(runtime, initialScenePhase)

    val app = KeyVaultAppCore(controllers)
    val auth = KeyVaultAuthCore(controllers)
    val accounts = KeyVaultAccountsCore(controllers)
    val appLink = KeyVaultAppLinkCore(controllers)
    val vault = KeyVaultVaultCore(controllers)
    val send = KeyVaultSendCore(controllers)
    val addItem = KeyVaultAddItemCore(controllers)
    val generator = KeyVaultGeneratorCore(controllers)
    val watchtower = KeyVaultWatchtowerCore(controllers)
    val autofill = KeyVaultAutofillCore(controllers)
    val agents = KeyVaultAgentsCore(controllers)
    val settings = KeyVaultSettingsCore(controllers)
    val billing = KeyVaultBillingCore(controllers)
    val navigation = KeyVaultNavigationCore(controllers)
    val dialogs = KeyVaultDialogsCore(controllers)
}
