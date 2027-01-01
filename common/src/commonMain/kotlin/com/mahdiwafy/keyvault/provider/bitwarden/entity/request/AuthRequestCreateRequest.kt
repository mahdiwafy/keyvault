package com.mahdiwafy.keyvault.provider.bitwarden.entity.request

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * A new login-with-device request, see `POST /api/auth-requests`.
 * Unauthenticated: the server only accepts it for a device identifier
 * it already knows for the account (a device that signed in before).
 */
@Serializable
data class AuthRequestCreateRequest(
    @SerialName("email")
    val email: String,
    /** Base64 SPKI of the ephemeral RSA key pair of this request. */
    @SerialName("publicKey")
    val publicKey: String,
    /** The identifier of this device, as sent at login. */
    @SerialName("deviceIdentifier")
    val deviceIdentifier: String,
    /** One-time code the token request later proves possession of. */
    @SerialName("accessCode")
    val accessCode: String,
)
