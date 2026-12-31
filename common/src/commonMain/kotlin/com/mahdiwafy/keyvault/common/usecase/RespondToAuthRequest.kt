package com.mahdiwafy.keyvault.common.usecase

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.model.DAuthRequest

/**
 * Approves or denies the login request the user was shown. An
 * approval encrypts the user key to the public key of that request,
 * and fails if the server no longer reports it as pending with the
 * same key.
 */
interface RespondToAuthRequest : (DAuthRequest, Boolean) -> IO<Unit>
