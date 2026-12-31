package com.mahdiwafy.keyvault.provider.bitwarden.usecase

import com.mahdiwafy.keyvault.common.exception.credential.CredentialNotStoredException
import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.io.bind
import com.mahdiwafy.keyvault.common.io.ioEffect
import com.mahdiwafy.keyvault.common.model.AddCredentialCipherRequest
import com.mahdiwafy.keyvault.common.model.AddCredentialCipherRequestPasskeyData
import com.mahdiwafy.keyvault.common.model.AddCredentialCipherRequestPasswordData
import com.mahdiwafy.keyvault.common.service.crypto.CryptoGenerator
import com.mahdiwafy.keyvault.common.service.text.Base64Service
import com.mahdiwafy.keyvault.common.usecase.AddCredentialCipher
import com.mahdiwafy.keyvault.common.usecase.GetPasswordStrength
import com.mahdiwafy.keyvault.core.store.bitwarden.BitwardenCipher
import com.mahdiwafy.keyvault.data.bitwarden.Cipher
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.util.ModifyCipherById
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.util.CipherPart
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.util.CipherParts
import kotlin.collections.orEmpty
import kotlin.collections.plus
import kotlin.time.Clock
import kotlin.time.Instant

/**
 * @author Wafy
 */
class AddCredentialCipherImpl(
    private val modifyCipherById: ModifyCipherById,
    private val cryptoGenerator: CryptoGenerator,
    private val base64Service: Base64Service,
    private val getPasswordStrength: GetPasswordStrength,
) : AddCredentialCipher {
    companion object {
        private const val TAG = "AddCredentialCipher"
    }

    override fun invoke(
        request: AddCredentialCipherRequest,
    ): IO<AddCredentialCipher.Result> = ioEffect {
        val createdAt = Clock.System.now()
        var targetFound = false
        val changedCipherIds = modifyCipherById(
            setOf(request.cipherId),
            parts = when (request.data) {
                is AddCredentialCipherRequestPasskeyData -> CipherParts.Of(
                    CipherPart.LoginFido2Credentials,
                )

                is AddCredentialCipherRequestPasswordData -> CipherParts.Of(
                    CipherPart.LoginUsername,
                    CipherPart.LoginPassword,
                    CipherPart.LoginPasswordRevisionDate,
                )
            },
        ) { model ->
            if (model.data_.type != BitwardenCipher.Type.Login || model.data_.login == null) {
                throw CredentialNotStoredException()
            }
            targetFound = true
            when (val data = request.data) {
                is AddCredentialCipherRequestPasskeyData -> {
                    addPasskeyCredential(
                        cipher = model,
                        data = data,
                        createdAt = createdAt,
                    )
                }
                is AddCredentialCipherRequestPasswordData -> {
                    addPasswordCredential(
                        cipher = model,
                        data = data,
                        createdAt = createdAt,
                    )
                }
            }
        }.bind()
        when {
            request.cipherId in changedCipherIds -> AddCredentialCipher.Result.Stored
            targetFound && request.data is AddCredentialCipherRequestPasswordData ->
                AddCredentialCipher.Result.Unchanged
            else -> throw CredentialNotStoredException()
        }
    }

    private suspend fun addPasskeyCredential(
        cipher: Cipher,
        data: AddCredentialCipherRequestPasskeyData,
        createdAt: Instant,
    ): Cipher {
        var new = cipher

        val oldCredentials = cipher.data_.login?.fido2Credentials.orEmpty()
        val newCredentials = kotlin.run {
            val passkey = BitwardenCipher.Login.Fido2Credentials(
                credentialId = data.credentialId,
                keyType = data.keyType,
                keyAlgorithm = data.keyAlgorithm,
                keyCurve = data.keyCurve,
                keyValue = data.keyValue,
                rpId = data.rpId,
                rpName = data.rpName,
                counter = data.counter?.toString().orEmpty(),
                userHandle = data.userHandle,
                userName = data.userName,
                userDisplayName = data.userDisplayName,
                discoverable = data.discoverable.toString(),
                creationDate = createdAt,
                prfSecret = data.prfSecret,
            )
            listOf(passkey)
        }
        if (newCredentials.isEmpty()) {
            return new
        }
        new = new.copy(
            data_ = new.data_.copy(
                login = new.data_.login?.copy(
                    fido2Credentials = oldCredentials + newCredentials,
                ),
            ),
        )
        return new
    }

    private suspend fun addPasswordCredential(
        cipher: Cipher,
        data: AddCredentialCipherRequestPasswordData,
        createdAt: Instant,
    ): Cipher {
        var new = cipher

        val newLogin = BitwardenCipher.Login.of(
            cryptoGenerator = cryptoGenerator,
            base64Service = base64Service,
            getPasswordStrength = getPasswordStrength,
            now = createdAt,
            old = cipher.data_,
            // new fields
            _username = data.id,
            _password = data.password,
        )
        new = new.copy(
            data_ = new.data_.copy(
                login = newLogin,
            ),
        )
        return new
    }
}
