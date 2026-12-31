package com.mahdiwafy.keyvault.android

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.credentials.GetCredentialResponse
import androidx.credentials.PasswordCredential
import androidx.credentials.provider.ProviderGetCredentialRequest
import com.mahdiwafy.keyvault.common.model.DSecret

@RequiresApi(Build.VERSION_CODES.UPSIDE_DOWN_CAKE)
class PasswordProviderGetRequest {

    suspend fun processGetCredentialsRequest(
        request: ProviderGetCredentialRequest,
        credential: DSecret,
    ): GetCredentialResponse {
        val login = requireNotNull(credential.login)
        val id = requireNotNull(login.username)
        val password = requireNotNull(login.password)
        return GetCredentialResponse(
            PasswordCredential(
                id = id,
                password = password,
            ),
        )
    }
}
