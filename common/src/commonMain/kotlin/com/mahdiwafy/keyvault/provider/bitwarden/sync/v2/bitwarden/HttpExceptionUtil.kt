package com.mahdiwafy.keyvault.provider.bitwarden.sync.v2.bitwarden

import com.mahdiwafy.keyvault.common.exception.ApiException
import com.mahdiwafy.keyvault.common.exception.HttpException
import com.mahdiwafy.keyvault.common.model.SyncFailureCause
import com.mahdiwafy.keyvault.common.util.causeChain
import com.mahdiwafy.keyvault.provider.bitwarden.api.builder.REFRESH_TOKEN_ROUTE
import com.mahdiwafy.keyvault.provider.bitwarden.api.builder.SYNC_ROUTE
import com.mahdiwafy.keyvault.provider.bitwarden.crypto.UntrustedAccountKeysException
import com.mahdiwafy.keyvault.provider.bitwarden.transport.MutualTlsCertificateMissingException
import io.ktor.http.HttpStatusCode

internal fun Throwable.hasHttpStatusCode(
    statusCode: HttpStatusCode,
): Boolean =
    this is HttpException &&
        this.statusCode == statusCode

internal fun Throwable.hasHttpStatusCode(
    vararg statusCodes: HttpStatusCode,
): Boolean =
    this is HttpException &&
        this.statusCode in statusCodes

/** A denied item or upload can still have a valid session. Only classify account-level rejections. */
internal fun Throwable.bitwardenSyncFailureCause(): SyncFailureCause {
    val chain = causeChain()
    val response = chain.filterIsInstance<HttpException>().firstOrNull()
    return when {
        chain.any { it is UntrustedProfileException || it is UntrustedAccountKeysException } ->
            SyncFailureCause.UNTRUSTED_PROFILE
        chain.any { it is MutualTlsCertificateMissingException } -> SyncFailureCause.CERTIFICATE_MISSING
        response?.route == REFRESH_TOKEN_ROUTE && response.isRefreshRejected() -> SyncFailureCause.REFRESH_REJECTED
        response?.route == SYNC_ROUTE && response.statusCode == HttpStatusCode.Unauthorized ->
            SyncFailureCause.SESSION_UNAUTHORIZED
        else -> SyncFailureCause.SYNC
    }
}

private fun HttpException.isRefreshRejected(): Boolean = when (statusCode) {
    HttpStatusCode.Unauthorized, HttpStatusCode.Forbidden -> true
    HttpStatusCode.BadRequest -> this is ApiException && error == "invalid_grant"
    else -> false
}
