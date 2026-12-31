package com.mahdiwafy.keyvault.provider.bitwarden.usecase

import com.mahdiwafy.keyvault.common.io.runCatchingNonFatal
import com.mahdiwafy.keyvault.common.model.DGpgKeyserverResult
import com.mahdiwafy.keyvault.common.service.crypto.GpgCertificateMaterialReconcileResult
import com.mahdiwafy.keyvault.common.service.crypto.GpgCertificateMaterialReconciler
import com.mahdiwafy.keyvault.common.service.crypto.GpgKeyMetadataResolver
import com.mahdiwafy.keyvault.common.service.crypto.resolveDownloadedGpgKeyMetadata
import com.mahdiwafy.keyvault.common.service.gpgagent.normalizeGpgFingerprint
import com.mahdiwafy.keyvault.common.service.gpgkeyserver.resolveGpgKeyserverRefreshKey
import com.mahdiwafy.keyvault.core.store.bitwarden.BitwardenCipher
import com.mahdiwafy.keyvault.provider.bitwarden.mapper.toDomain

/** Rechecks eligibility against the row being updated, not the pre-download snapshot. */
internal fun BitwardenCipher.gpgKeyForRefresh(
    expectedAccountId: String,
    expectedFingerprint: String,
): BitwardenCipher.GpgKey? {
    val isEligible = accountId == expectedAccountId && deletedDate == null && !service.deleted
    return if (isEligible) {
        resolveGpgKeyserverRefreshKey(
            key = gpgKey?.toDomain(),
            legacyField = { name -> fields.firstOrNull { it.name == name }?.value },
        )
            ?.takeIf { it.fingerprint == expectedFingerprint }
            ?.let { resolved ->
                // Preserve absent private material as stored, so an unchanged refresh does
                // not become a write solely because an empty string was normalized to null.
                (gpgKey ?: BitwardenCipher.GpgKey()).copy(
                    publicKeyArmored = resolved.publicKeyArmored,
                    fingerprint = resolved.fingerprint,
                )
            }
    } else {
        null
    }
}

/**
 * Returns null on a failed refresh, leaving the original material and metadata untouched.
 * Local evidence is persisted even when it cannot be included in a transferable certificate.
 * Neither input is discarded to repair malformed material.
 */
internal fun BitwardenCipher.GpgKey.withGpgKeyserverRefresh(
    expectedPrimaryFingerprint: String,
    result: DGpgKeyserverResult,
    reconciler: GpgCertificateMaterialReconciler,
    resolver: GpgKeyMetadataResolver,
): BitwardenCipher.GpgKey? = runCatchingNonFatal {
    val fingerprint = expectedPrimaryFingerprint.normalizeGpgFingerprint()
    if (publicKeyArmored.isNullOrBlank() || !privateKeyArmored.isNullOrBlank()) {
        return@runCatchingNonFatal null
    }
    if (
        result.publicKeyArmored.isNullOrBlank() ||
        result.fingerprint.normalizeGpgFingerprint() != fingerprint
    ) {
        return@runCatchingNonFatal null
    }
    val merged = reconciler.reconcile(
        expectedPrimaryFingerprint = fingerprint,
        existingPublicCertificate = publicKeyArmored,
        existingSecretCertificate = null,
        incomingPublicCertificate = result.publicKeyArmored,
        incomingSecretCertificate = null,
    ) as? GpgCertificateMaterialReconcileResult.Success
        ?: return@runCatchingNonFatal null
    if (
        merged.primaryFingerprint != fingerprint || merged.localPublicMaterial.isBlank()
    ) {
        return@runCatchingNonFatal null
    }
    if (merged.localSecretMaterial != null || merged.transferableSecretKey != null) {
        return@runCatchingNonFatal null
    }
    val metadata = resolver.resolveDownloadedGpgKeyMetadata(
        publicKeyArmored = merged.localPublicMaterial,
        fingerprint = fingerprint,
    )
    copy(
        publicKeyArmored = merged.localPublicMaterial,
        fingerprint = fingerprint,
        metadata = metadata,
    )
}.getOrNull()
