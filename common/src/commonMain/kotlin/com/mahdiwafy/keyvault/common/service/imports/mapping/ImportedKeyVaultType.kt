package com.mahdiwafy.keyvault.common.service.imports.mapping

import com.mahdiwafy.keyvault.common.model.DSecret
import com.mahdiwafy.keyvault.common.model.create.CreateRequest
import com.mahdiwafy.keyvault.common.service.imports.ImportSkipReason
import com.mahdiwafy.keyvault.core.store.bitwarden.BitwardenCipher
import com.mahdiwafy.keyvault.feature.environments.EnvironmentFormat
import com.mahdiwafy.keyvault.feature.environments.EnvironmentPayload
import com.mahdiwafy.keyvault.feature.environments.EnvironmentValueSource
import com.mahdiwafy.keyvault.feature.environments.isWritable
import com.mahdiwafy.keyvault.feature.environments.withoutReferences
import com.mahdiwafy.keyvault.provider.bitwarden.codec.transport.BitwardenTransportFields
import com.mahdiwafy.keyvault.provider.bitwarden.mapper.toDomain

/**
 * An item read back into a type only KeyVault has. Where a format has no such
 * type — the Bitwarden wire, KeyVault's own exports, CXF — KeyVault writes the
 * item as a secure note that carries it in custom fields.
 *
 * @property clearedReferenceCount The variables of the [environment] whose
 *   item reference was cleared, see [ImportSkipReason.EnvironmentReference].
 */
internal data class ImportedKeyVaultType(
    val type: DSecret.Type,
    val fields: List<BitwardenCipher.Field>,
    val gpgKey: CreateRequest.GpgKey = CreateRequest.GpgKey(),
    val environment: EnvironmentPayload.Decoded? = null,
    val clearedReferenceCount: Int = 0,
)

/**
 * Reads the KeyVault type of an item of the given [type], or returns `null` for
 * an environment the vault would not write, see [ImportSkipReason.Environment].
 * Only a secure note can carry one; other types keep user fields with matching
 * names untouched.
 */
internal fun importedKeyVaultTypeOrNull(
    type: BitwardenCipher.Type,
    fields: List<BitwardenCipher.Field>,
): ImportedKeyVaultType? = importedKeyVaultTypeOrNull(
    decoded = BitwardenTransportFields.decodeType(type, fields),
)

/**
 * The KeyVault type of an item whose transport fields [decoded] to it, see
 * [importedKeyVaultTypeOrNull].
 */
internal fun importedKeyVaultTypeOrNull(
    decoded: BitwardenTransportFields.Decoded,
): ImportedKeyVaultType? {
    val environment = decoded.environment
    val gpgKey = decoded.gpgKey
    return when {
        environment != null -> importedEnvironmentOrNull(environment, decoded.fields)

        gpgKey != null -> ImportedKeyVaultType(
            type = DSecret.Type.GpgKey,
            fields = decoded.fields,
            gpgKey = CreateRequest.GpgKey(
                privateKeyArmored = gpgKey.privateKeyArmored,
                publicKeyArmored = gpgKey.publicKeyArmored,
                fingerprint = gpgKey.fingerprint,
            ),
        )

        else -> ImportedKeyVaultType(decoded.type.toDomain(), decoded.fields)
    }
}

private fun importedEnvironmentOrNull(
    environment: BitwardenCipher.Environment,
    fields: List<BitwardenCipher.Field>,
): ImportedKeyVaultType? {
    // A reference holds a provider id of the source account, so it is cleared,
    // as when an environment is copied to another account. A document this
    // version can not fully read might hide one, so it is not imported at all.
    // Checked before the references are cleared too, as clearing them encodes
    // the document again, which throws for one larger than KeyVault writes.
    val decoded = environment.document?.let(EnvironmentFormat::decode)
    val payload = decoded
        ?.takeIf { it.isWritable() }
        .withoutReferences()
        ?.takeIf { it.isWritable() }
        ?: return null
    return ImportedKeyVaultType(
        type = DSecret.Type.Environment,
        fields = fields,
        environment = payload,
        clearedReferenceCount = decoded?.definition?.variables
            ?.count { it.source is EnvironmentValueSource.Reference }
            ?: 0,
    )
}
