package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.io.ioEffect
import com.mahdiwafy.keyvault.common.model.DSecret
import com.mahdiwafy.keyvault.common.service.passkey.toWebAuthnCredential
import com.mahdiwafy.keyvault.common.usecase.PasskeyTarget
import com.mahdiwafy.keyvault.common.usecase.PasskeyTargetCheck
import com.mahdiwafy.keyvault.util.webauthn.canAnswer

/**
 * @author Wafy
 */
class PasskeyTargetCheckImpl : PasskeyTargetCheck {
    // Every picker offers exactly the passkeys the authenticator can then sign with.
    override fun invoke(
        credential: DSecret.Login.Fido2Credentials,
        target: PasskeyTarget,
    ): IO<Boolean> = ioEffect {
        credential.toWebAuthnCredential().canAnswer(
            rpId = target.rpId,
            allowed = target.allowed,
        )
    }
}

fun isSubdomain(
    domain: String,
    request: String,
): Boolean {
    val domainParts = domain.split('.')
    val requestParts = request.split('.')

    val offset = requestParts.size - domainParts.size
    if (offset < 0) {
        return false
    }

    return domainParts.withIndex().all { (passkeyRpIdIndex, passkeyRpIdPart) ->
        val requestRpIdIndex = passkeyRpIdIndex + offset
        val requestRpIdPart = requestParts[requestRpIdIndex]
        requestRpIdPart == passkeyRpIdPart
    }
}
