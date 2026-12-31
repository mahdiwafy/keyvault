package com.mahdiwafy.keyvault.android.autofillkeyboard

import android.os.SystemClock
import com.mahdiwafy.keyvault.feature.autofillkeyboard.CarriedContexts
import com.mahdiwafy.keyvault.feature.autofillkeyboard.afterScreenClosed
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * The contexts the keyboard carries from one field to another, see
 * [CarriedContexts]. App-wide: KeyVault's activity ends the round trip
 * that the keyboard service started, and the service may be destroyed in
 * between. Holds the app and website of a field or two, no vault data,
 * as the fill context store does.
 */
class AutofillKeyboardCarriedContextStore(
    private val now: () -> Long = SystemClock::elapsedRealtime,
) {
    private val sink = MutableStateFlow(CarriedContexts())

    val contexts: StateFlow<CarriedContexts> = sink.asStateFlow()

    fun update(transform: CarriedContexts.() -> CarriedContexts) {
        sink.update(transform)
    }

    /** KeyVault's activity went away, whether the user finished or cancelled. */
    fun onScreenClosed() {
        val nowMs = now()
        update { afterScreenClosed(nowMs) }
    }
}
