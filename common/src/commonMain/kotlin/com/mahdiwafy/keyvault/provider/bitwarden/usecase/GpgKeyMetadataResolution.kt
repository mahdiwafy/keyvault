package com.mahdiwafy.keyvault.provider.bitwarden.usecase

import com.mahdiwafy.keyvault.common.service.crypto.GpgKeyMetadataResolver
import com.mahdiwafy.keyvault.common.service.gpgagent.isCanonical
import com.mahdiwafy.keyvault.common.service.gpgagent.normalizeGpgFingerprint
import com.mahdiwafy.keyvault.core.store.bitwarden.BitwardenCipher

internal fun BitwardenCipher.GpgKey.resolveGpgMetadata(
    old: BitwardenCipher.GpgKey?,
    resolver: GpgKeyMetadataResolver?,
): BitwardenCipher.GpgKey {
    val reusableInventory = old
        ?.metadata
        ?.takeIf { it.isCanonical && old.hasSameGpgMaterial(this) }
    val resolvedMetadata = resolver?.resolve(
        privateKeyArmored = privateKeyArmored,
        publicKeyArmored = publicKeyArmored,
        fingerprint = fingerprint,
    )?.metadata
        ?: metadata?.takeIf { it.isCanonical }
        ?: reusableInventory
    return copy(
        metadata = resolvedMetadata,
    )
}

internal fun BitwardenCipher.GpgKey.hasSameGpgMaterial(
    other: BitwardenCipher.GpgKey,
): Boolean =
    privateKeyArmored == other.privateKeyArmored &&
            publicKeyArmored == other.publicKeyArmored &&
            fingerprint.normalizeGpgFingerprintOrNull() == other.fingerprint.normalizeGpgFingerprintOrNull()

internal fun String?.normalizeGpgFingerprintOrNull(): String? =
    this
        ?.normalizeGpgFingerprint()
        ?.takeIf { it.isNotEmpty() }
