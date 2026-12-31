package com.mahdiwafy.keyvault.provider.bitwarden.codec

import com.mahdiwafy.keyvault.common.service.text.Base64Service
import com.mahdiwafy.keyvault.core.store.bitwarden.BitwardenProfile
import com.mahdiwafy.keyvault.provider.bitwarden.crypto.BitwardenKeyring
import com.mahdiwafy.keyvault.provider.bitwarden.entity.ProfileEntity

/**
 * Decodes the profile of the server. Its keys are the ones that the
 * [keyring] unwrapped from it, and so is its security version.
 */
fun BitwardenProfile.Companion.decode(
    accountId: String,
    entity: ProfileEntity,
    unofficialServer: Boolean,
    keyring: BitwardenKeyring,
    base64Service: Base64Service,
) = BitwardenProfile(
    accountId = accountId,
    profileId = entity.id,
    keyBase64 = base64Service.encodeToString(keyring.userKey.encoded),
    privateKeyBase64 = base64Service.encodeToString(keyring.privateKey.privateKey),
    securityVersion = keyring.securityVersion,
    avatarColor = entity.avatarColor,
    culture = entity.culture,
    name = entity.name.orEmpty(),
    email = entity.email,
    emailVerified = entity.emailVerified,
    premium = entity.premium,
    premiumFromOrganization = entity.premiumFromOrganization,
    creationDate = entity.creationDate,
    securityStamp = entity.securityStamp,
    twoFactorEnabled = entity.twoFactorEnabled,
    masterPasswordHint = entity.masterPasswordHint,
    unofficialServer = unofficialServer,
)
