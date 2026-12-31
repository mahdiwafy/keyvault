package com.mahdiwafy.keyvault.common.service.googledrive

import com.mahdiwafy.keyvault.common.service.http.StorageHttpClient
import com.mahdiwafy.keyvault.core.store.bitwarden.OAuthAccount
import com.mahdiwafy.keyvault.util.googledrive.GoogleDriveClient
import com.mahdiwafy.keyvault.util.googledrive.GoogleDriveClientConfig
import com.mahdiwafy.keyvault.util.googledrive.GoogleDriveUser
import com.mahdiwafy.keyvault.util.googledrive.KtorGoogleDriveClient
import io.ktor.client.HttpClient

fun interface GoogleDriveClientFactory {
    /** Creates a client that gets its access tokens for the [account]. */
    suspend fun create(
        account: OAuthAccount,
    ): GoogleDriveClient
}

class KtorGoogleDriveClientFactory(
    private val httpClient: StorageHttpClient,
    private val authService: GoogleDriveAuthService,
) : GoogleDriveClientFactory {
    override suspend fun create(
        account: OAuthAccount,
    ): GoogleDriveClient = KtorGoogleDriveClient(
        httpClient = httpClient.client,
        config = GoogleDriveClientConfig(
            accessTokenProvider = { forceRefresh ->
                authService.accessToken(account, forceRefresh)
            },
        ),
    )
}

/** Identifies the user of a fresh access token, before an account exists. */
internal suspend fun identifyGoogleDriveUser(
    httpClient: HttpClient,
    accessToken: String,
): GoogleDriveUser = KtorGoogleDriveClient(
    httpClient = httpClient,
    config = GoogleDriveClientConfig(
        accessTokenProvider = { accessToken },
    ),
).about()
