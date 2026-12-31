package com.mahdiwafy.keyvault.android

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.credentials.provider.BeginGetCredentialRequest
import androidx.credentials.provider.BeginGetCredentialResponse
import com.mahdiwafy.keyvault.common.model.EquivalentDomainsBuilderFactory
import com.mahdiwafy.keyvault.common.model.MasterSession
import com.mahdiwafy.keyvault.common.usecase.GetCiphers
import com.mahdiwafy.keyvault.common.usecase.GetPrivilegedApps
import com.mahdiwafy.keyvault.common.usecase.GetProfiles
import com.mahdiwafy.keyvault.common.usecase.GetSuggestions
import com.mahdiwafy.keyvault.common.usecase.filterHiddenProfiles
import com.mahdiwafy.keyvault.di.resolveOrCancel
import kotlinx.coroutines.flow.first

@RequiresApi(Build.VERSION_CODES.UPSIDE_DOWN_CAKE)
class PasskeyBeginGetUnlockFlow(
    private val passkeyBeginGetRequest: PasskeyBeginGetRequest,
) {

    suspend fun processUnlockedVault(
        session: MasterSession.Key,
        request: BeginGetCredentialRequest,
        userVerified: Boolean,
    ): BeginGetCredentialResponse {
        val getCiphers = session.session.resolveOrCancel { get<GetCiphers>() }
        val getProfiles = session.session.resolveOrCancel { get<GetProfiles>() }
        val getSuggestions = session.session.resolveOrCancel { get<GetSuggestions<Any?>>() }
        val getPrivilegedApps = session.session.resolveOrCancel { get<GetPrivilegedApps>() }
        val equivalentDomainsBuilderFactory = session.session.resolveOrCancel { get<EquivalentDomainsBuilderFactory>() }
        val ciphers = filterHiddenProfiles(
            getProfiles = getProfiles,
            getCiphers = getCiphers,
            filter = null,
        ).first()
        val privilegedApps = getPrivilegedApps()
            .first()
        return passkeyBeginGetRequest.processGetCredentialsRequest(
            cipherHistoryOpenedRepository = session.session.resolveOrCancel { get() },
            getSuggestions = getSuggestions,
            equivalentDomainsBuilderFactory = equivalentDomainsBuilderFactory,
            request = request,
            ciphers = ciphers,
            privilegedApps = privilegedApps,
            userVerified = userVerified,
        )
    }
}
