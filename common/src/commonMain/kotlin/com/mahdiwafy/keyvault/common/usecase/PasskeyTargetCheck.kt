package com.mahdiwafy.keyvault.common.usecase

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.model.DSecret
import com.mahdiwafy.keyvault.util.webauthn.WebAuthnAllowedCredentialDescriptors

/**
 * A sign-in request a passkey is picked for: the resolved relying party and the
 * credentials it [allowed].
 */
data class PasskeyTarget(
    val rpId: String,
    val allowed: WebAuthnAllowedCredentialDescriptors = WebAuthnAllowedCredentialDescriptors.NONE,
)

interface PasskeyTargetCheck : (DSecret.Login.Fido2Credentials, PasskeyTarget) -> IO<Boolean>
