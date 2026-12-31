package com.mahdiwafy.keyvault.common.usecase

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.model.AddCredentialCipherRequest

/**
 * Stores a credential in an editable login. An unavailable or unsuitable target fails the IO.
 * A new passkey always returns [Result.Stored]; an existing password may return [Result.Unchanged].
 */
interface AddCredentialCipher : (
    AddCredentialCipherRequest,
) -> IO<AddCredentialCipher.Result> {
    enum class Result {
        Stored,
        Unchanged,
    }
}
