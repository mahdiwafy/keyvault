package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.model.BiometricStatus
import com.mahdiwafy.keyvault.common.model.Fingerprint
import com.mahdiwafy.keyvault.common.model.UnlockMethodStatus
import com.mahdiwafy.keyvault.common.model.UnlockMethods
import com.mahdiwafy.keyvault.common.service.settings.SettingsReadRepository
import com.mahdiwafy.keyvault.common.service.vault.FingerprintReadRepository
import com.mahdiwafy.keyvault.common.usecase.BiometricStatusUseCase
import com.mahdiwafy.keyvault.common.usecase.Fido2UnlockAvailability
import com.mahdiwafy.keyvault.common.usecase.GetUnlockAvailability
import com.mahdiwafy.keyvault.common.usecase.WindowCoroutineScope
import com.mahdiwafy.keyvault.common.usecase.YubiKeyUnlockAvailability
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.shareIn

class GetUnlockAvailabilityImpl(
    settings: SettingsReadRepository,
    fingerprints: FingerprintReadRepository,
    biometricStatus: BiometricStatusUseCase,
    yubiKey: YubiKeyUnlockAvailability,
    fido2: Fido2UnlockAvailability,
    scope: WindowCoroutineScope,
) : GetUnlockAvailability {
    private val methods = combine(fingerprints.get(), biometricStatus()) { tokens, status ->
        unlockMethods(tokens, status is BiometricStatus.Available, yubiKey, fido2)
    }.distinctUntilChanged()

    // The picker and fallback switch subscribe independently. Share only non-secret state.
    private val availability = combine(methods, settings.getAutoUnlockSettings()) { methods, preference ->
        preference.resolve(methods)
    }.distinctUntilChanged().shareIn(
        scope = scope,
        started = SharingStarted.WhileSubscribed(replayExpirationMillis = 0),
        replay = 1,
    )

    override fun invoke() = availability
}

/** At unlock, biometric support also depends on the timeout and the platform key. */
internal fun unlockMethods(
    tokens: Fingerprint?,
    biometricSupported: Boolean,
    yubiKey: YubiKeyUnlockAvailability,
    fido2: Fido2UnlockAvailability,
) = UnlockMethods(
    biometric = UnlockMethodStatus(biometricSupported, tokens?.biometric != null),
    yubiKey = UnlockMethodStatus(yubiKey.isSupported(), tokens?.yubiKey != null),
    fido2 = UnlockMethodStatus(fido2.isSupported(), tokens?.fido2 != null),
)
