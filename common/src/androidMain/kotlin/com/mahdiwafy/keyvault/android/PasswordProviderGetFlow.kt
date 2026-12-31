package com.mahdiwafy.keyvault.android

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.credentials.GetCredentialResponse
import androidx.credentials.provider.ProviderGetCredentialRequest
import com.mahdiwafy.keyvault.common.io.attempt
import com.mahdiwafy.keyvault.common.io.bind
import com.mahdiwafy.keyvault.common.model.AddCipherOpenedHistoryRequest
import com.mahdiwafy.keyvault.common.model.DSecret
import com.mahdiwafy.keyvault.common.model.MasterSession
import com.mahdiwafy.keyvault.common.usecase.AddCipherUsedAutofillHistory
import com.mahdiwafy.keyvault.common.usecase.GetCiphers
import com.mahdiwafy.keyvault.di.resolveOrCancel
import kotlinx.coroutines.flow.first

@RequiresApi(Build.VERSION_CODES.UPSIDE_DOWN_CAKE)
class PasswordProviderGetFlow(
    private val getCredentialRequestUtils: PasswordProviderGetRequest,
) {

    suspend fun processUnlockedVault(
        session: MasterSession.Key,
        request: ProviderGetCredentialRequest,
        args: PasswordProviderGetActivityArgs,
        userVerified: Boolean,
    ): GetCredentialResponse {
        val getCiphers = session.session.resolveOrCancel { get<GetCiphers>() }
        val ciphers = getCiphers()
            .first()
        val credential = findPasswordCipherOrNull(
            ciphers = ciphers,
            args = args,
        )
        requireNotNull(credential)

        return getCredentialRequestUtils.processGetCredentialsRequest(
            request = request,
            credential = credential,
        )
    }

    suspend fun recordUsage(
        session: MasterSession.Key,
        args: PasswordProviderGetActivityArgs,
    ) {
        val addCipherUsedAutofillHistory = session.session.resolveOrCancel { get<AddCipherUsedAutofillHistory>() }
        addCipherUsedAutofillHistory(
            AddCipherOpenedHistoryRequest(
                accountId = args.accountId,
                cipherId = args.cipherId,
            ),
        ).attempt().bind()
    }
}

internal fun findPasswordCipherOrNull(
    ciphers: List<DSecret>,
    args: PasswordProviderGetActivityArgs,
): DSecret? = ciphers.firstOrNull { cipher ->
    if (
        args.accountId != cipher.accountId ||
        args.cipherId != cipher.id
    ) {
        return@firstOrNull false
    }

    val login = cipher.login ?: return@firstOrNull false
    login.username == args.id && login.password != null
}
