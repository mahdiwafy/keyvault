package com.mahdiwafy.keyvault.apple.settings

import com.mahdiwafy.keyvault.apple.core.KeyVaultCancellable
import com.mahdiwafy.keyvault.common.io.launchIn
import com.mahdiwafy.keyvault.common.usecase.GetDebugPremium
import com.mahdiwafy.keyvault.common.usecase.PutDebugPremium
import com.mahdiwafy.keyvault.platform.util.isRelease
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch

/** Uses the same persisted Premium override as the Compose Development settings. */
internal class DebugSettingsController(
    private val getDebugPremium: GetDebugPremium,
    private val putDebugPremium: PutDebugPremium,
    private val scope: CoroutineScope,
    private val release: Boolean = isRelease,
) {
    fun observe(
        onChange: (DebugSettingsSnapshot) -> Unit,
    ): KeyVaultCancellable {
        val job = scope.launch {
            if (release) {
                onChange(DebugSettingsSnapshot(loaded = true))
                return@launch
            }
            getDebugPremium().collect { enabled ->
                onChange(
                    DebugSettingsSnapshot(
                        loaded = true,
                        premiumOverrideAvailable = true,
                        premiumOverrideEnabled = enabled,
                    ),
                )
            }
        }
        return KeyVaultCancellable(job)
    }

    fun setPremiumOverride(enabled: Boolean) {
        if (release) return
        putDebugPremium(enabled).launchIn(scope)
    }
}
