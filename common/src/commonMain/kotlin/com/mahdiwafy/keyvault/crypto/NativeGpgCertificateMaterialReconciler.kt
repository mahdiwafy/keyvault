package com.mahdiwafy.keyvault.crypto

import com.mahdiwafy.keyvault.common.service.crypto.GpgCertificateMaterialContributions
import com.mahdiwafy.keyvault.common.service.crypto.GpgCertificateMaterialInputContribution
import com.mahdiwafy.keyvault.common.service.crypto.GpgCertificateMaterialInputError
import com.mahdiwafy.keyvault.common.service.crypto.GpgCertificateMaterialOperationalError
import com.mahdiwafy.keyvault.common.service.crypto.GpgCertificateMaterialPairError
import com.mahdiwafy.keyvault.common.service.crypto.GpgCertificateMaterialReconcileFailure
import com.mahdiwafy.keyvault.common.service.crypto.GpgCertificateMaterialReconcileResult
import com.mahdiwafy.keyvault.common.service.crypto.GpgCertificateMaterialReconciler
import com.mahdiwafy.keyvault.common.service.crypto.GpgCertificateMaterialWithheldReason
import com.mahdiwafy.keyvault.common.service.gpgagent.normalizeGpgFingerprint
import com.mahdiwafy.keyvault.nativecrypto.NativeCrypto
import com.mahdiwafy.keyvault.nativecrypto.NativeCryptoErrorCode
import com.mahdiwafy.keyvault.nativecrypto.NativeCryptoException
import com.mahdiwafy.keyvault.nativecrypto.NativeOpenPgpCertificateMaterialContributions
import com.mahdiwafy.keyvault.nativecrypto.NativeOpenPgpCertificateMaterialInputContribution
import com.mahdiwafy.keyvault.nativecrypto.NativeOpenPgpCertificateMaterialInputError
import com.mahdiwafy.keyvault.nativecrypto.NativeOpenPgpCertificateMaterialPairError
import com.mahdiwafy.keyvault.nativecrypto.NativeOpenPgpCertificateMaterialReconcileFailure
import com.mahdiwafy.keyvault.nativecrypto.NativeOpenPgpCertificateMaterialReconcileV2Result
import com.mahdiwafy.keyvault.nativecrypto.NativeOpenPgpCertificateMaterialWithheldReason
import com.mahdiwafy.keyvault.nativecrypto.isValidOpenPgpFingerprint

private typealias NativeReconcileSuccess =
    NativeOpenPgpCertificateMaterialReconcileV2Result.Success

object NativeGpgCertificateMaterialReconciler : GpgCertificateMaterialReconciler {
    override fun reconcile(
        expectedPrimaryFingerprint: String,
        existingPublicCertificate: String?,
        existingSecretCertificate: String?,
        incomingPublicCertificate: String?,
        incomingSecretCertificate: String?,
    ): GpgCertificateMaterialReconcileResult {
        val fingerprint = expectedPrimaryFingerprint.normalizeGpgFingerprint()
        if (!fingerprint.isValidOpenPgpFingerprint()) {
            return GpgCertificateMaterialReconcileResult.Error(
                GpgCertificateMaterialReconcileFailure.Pair(
                    GpgCertificateMaterialPairError.FingerprintMismatch,
                ),
            )
        }
        val existingPublic = existingPublicCertificate?.encodeToByteArray()
        val incomingPublic = incomingPublicCertificate?.encodeToByteArray()
        val existingSecret = existingSecretCertificate?.encodeToByteArray()
        val incomingSecret = incomingSecretCertificate?.encodeToByteArray()
        return try {
            when (
                val result =
                    NativeCrypto.openPgp.reconcileCertificateMaterialV2(
                        expectedPrimaryFingerprint = fingerprint,
                        existingPublicCertificate = existingPublic,
                        incomingPublicCertificate = incomingPublic,
                        existingSecretCertificate = existingSecret,
                        incomingSecretCertificate = incomingSecret,
                    )
            ) {
                is NativeOpenPgpCertificateMaterialReconcileV2Result.Success ->
                    result.toDomainAndErase()

                is NativeOpenPgpCertificateMaterialReconcileV2Result.Error -> {
                    GpgCertificateMaterialReconcileResult.Error(result.failure.toDomain())
                }
            }
        } catch (failure: NativeCryptoException) {
            if (failure.code != NativeCryptoErrorCode.RESOURCE_LIMIT) throw failure
            GpgCertificateMaterialReconcileResult.Error(
                GpgCertificateMaterialReconcileFailure.Operational(
                    GpgCertificateMaterialOperationalError.ResourceLimit,
                ),
            )
        } finally {
            existingPublic?.fill(0)
            incomingPublic?.fill(0)
            existingSecret?.fill(0)
            incomingSecret?.fill(0)
        }
    }
}

private fun NativeReconcileSuccess.toDomainAndErase(): GpgCertificateMaterialReconcileResult.Success =
    try {
        GpgCertificateMaterialReconcileResult.Success(
            localPublicMaterial = localPublicMaterial.decodeToString(
                throwOnInvalidSequence = true,
            ),
            localSecretMaterial = localSecretMaterial?.decodeToString(
                throwOnInvalidSequence = true,
            ),
            transferablePublicCertificate = transferablePublicCertificate?.decodeToString(
                throwOnInvalidSequence = true,
            ),
            transferableSecretKey = transferableSecretKey?.decodeToString(
                throwOnInvalidSequence = true,
            ),
            primaryFingerprint = primaryFingerprint,
            contributions = contributions.toDomain(),
            withheldReasons = withheldReasons.mapTo(mutableSetOf()) { it.toDomain() },
        )
    } finally {
        localPublicMaterial.fill(0)
        localSecretMaterial?.fill(0)
        transferablePublicCertificate?.fill(0)
        transferableSecretKey?.fill(0)
    }

private fun NativeOpenPgpCertificateMaterialContributions.toDomain() =
    GpgCertificateMaterialContributions(
        existingPublic = existingPublic.toDomain(),
        incomingPublic = incomingPublic.toDomain(),
        existingSecret = existingSecret.toDomain(),
        incomingSecret = incomingSecret.toDomain(),
    )

private fun NativeOpenPgpCertificateMaterialInputContribution.toDomain() =
    GpgCertificateMaterialInputContribution(
        present = present,
        uniquePublicEvidence = uniquePublicEvidence,
        uniqueSecretCapability = uniqueSecretCapability,
    )

private fun NativeOpenPgpCertificateMaterialWithheldReason.toDomain() =
    when (this) {
        NativeOpenPgpCertificateMaterialWithheldReason.NO_TRANSFERABLE_PUBLIC_CERTIFICATE -> {
            GpgCertificateMaterialWithheldReason.NoTransferablePublicCertificate
        }

        NativeOpenPgpCertificateMaterialWithheldReason.LOCAL_PUBLIC_EVIDENCE -> {
            GpgCertificateMaterialWithheldReason.LocalPublicEvidence
        }

        NativeOpenPgpCertificateMaterialWithheldReason.SECRET_MATERIAL_NOT_TRANSFERABLE -> {
            GpgCertificateMaterialWithheldReason.SecretMaterialNotTransferable
        }
    }

private fun NativeOpenPgpCertificateMaterialReconcileFailure.toDomain(): GpgCertificateMaterialReconcileFailure =
    when (this) {
        is NativeOpenPgpCertificateMaterialReconcileFailure.InvalidInputs -> {
            GpgCertificateMaterialReconcileFailure.InvalidInputs(
                existingPublic = existingPublic?.toDomain(),
                incomingPublic = incomingPublic?.toDomain(),
                existingSecret = existingSecret?.toDomain(),
                incomingSecret = incomingSecret?.toDomain(),
            )
        }

        is NativeOpenPgpCertificateMaterialReconcileFailure.Pair -> {
            GpgCertificateMaterialReconcileFailure.Pair(reason.toDomain())
        }
    }

private fun NativeOpenPgpCertificateMaterialInputError.toDomain(): GpgCertificateMaterialInputError =
    when (this) {
        NativeOpenPgpCertificateMaterialInputError.EMPTY_CERTIFICATE -> {
            GpgCertificateMaterialInputError.EmptyCertificate
        }

        NativeOpenPgpCertificateMaterialInputError.MALFORMED_CERTIFICATE -> {
            GpgCertificateMaterialInputError.MalformedCertificate
        }

        NativeOpenPgpCertificateMaterialInputError.UNSUPPORTED_KEY_VERSION -> {
            GpgCertificateMaterialInputError.UnsupportedKeyVersion
        }

        NativeOpenPgpCertificateMaterialInputError.FINGERPRINT_MISMATCH -> {
            GpgCertificateMaterialInputError.FingerprintMismatch
        }

        NativeOpenPgpCertificateMaterialInputError.COMPONENT_COLLISION -> {
            GpgCertificateMaterialInputError.ComponentCollision
        }

        NativeOpenPgpCertificateMaterialInputError.RESOURCE_LIMIT -> {
            GpgCertificateMaterialInputError.ResourceLimit
        }

        NativeOpenPgpCertificateMaterialInputError.UNSUPPORTED_TSK_LAYOUT -> {
            GpgCertificateMaterialInputError.UnsupportedTskLayout
        }
    }

private fun NativeOpenPgpCertificateMaterialPairError.toDomain(): GpgCertificateMaterialPairError =
    when (this) {
        NativeOpenPgpCertificateMaterialPairError.MISSING_MATERIAL -> {
            GpgCertificateMaterialPairError.MissingMaterial
        }

        NativeOpenPgpCertificateMaterialPairError.FINGERPRINT_MISMATCH -> {
            GpgCertificateMaterialPairError.FingerprintMismatch
        }

        NativeOpenPgpCertificateMaterialPairError.COMPONENT_COLLISION -> {
            GpgCertificateMaterialPairError.ComponentCollision
        }

        NativeOpenPgpCertificateMaterialPairError.RESOURCE_LIMIT -> {
            GpgCertificateMaterialPairError.ResourceLimit
        }

        NativeOpenPgpCertificateMaterialPairError.INVALID_REBUILT_OUTPUT -> {
            GpgCertificateMaterialPairError.InvalidRebuiltOutput
        }

        NativeOpenPgpCertificateMaterialPairError.CONFLICTING_SECRET_MATERIAL -> {
            GpgCertificateMaterialPairError.ConflictingSecretMaterial
        }
    }
