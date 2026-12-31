package com.mahdiwafy.keyvault.provider.bitwarden.usecase

import com.mahdiwafy.keyvault.common.io.bind
import com.mahdiwafy.keyvault.common.model.AccountId
import com.mahdiwafy.keyvault.common.model.PrivateKey
import com.mahdiwafy.keyvault.common.service.text.Base64Service
import com.mahdiwafy.keyvault.common.usecase.GetFingerprint
import com.mahdiwafy.keyvault.common.usecase.GetFingerprintByAccount
import com.mahdiwafy.keyvault.provider.bitwarden.repository.BitwardenProfileRepository
import kotlin.coroutines.CoroutineContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map

/**
 * @author Wafy
 */
class GetFingerprintByAccountImpl(
    private val profileRepository: BitwardenProfileRepository,
    private val base64Service: Base64Service,
    private val getFingerprint: GetFingerprint,
    private val dispatcher: CoroutineContext = Dispatchers.Default,
) : GetFingerprintByAccount {
    companion object {
        private const val TAG = "GetFingerprint.bitwarden"
    }

    private data class ProfileFingerprintData(
        val profileId: String,
        val privateKeyBase64: String,
    )

    override fun invoke(
        accountId: AccountId,
    ): Flow<String> = profileRepository
        .getById(accountId)
        .map { profileOrNull ->
            val profile = requireNotNull(profileOrNull) { "Profile not found." }
            ProfileFingerprintData(
                profileId = profile.profileId,
                privateKeyBase64 = profile.privateKeyBase64,
            )
        }
        .distinctUntilChanged()
        .map { args ->
            val privateKey = kotlin.run {
                val data = base64Service.decode(args.privateKeyBase64)
                PrivateKey(data)
            }
            getFingerprint(
                privateKey,
                args.profileId,
            ).bind()
        }
        .flowOn(dispatcher)
}
