package com.mahdiwafy.keyvault.provider.bitwarden.usecase

import com.mahdiwafy.keyvault.common.exception.watchtower.PasswordPwnedDisabledException
import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.io.bind
import com.mahdiwafy.keyvault.common.io.flatMap
import com.mahdiwafy.keyvault.common.io.ioEffect
import com.mahdiwafy.keyvault.common.io.ioRaise
import com.mahdiwafy.keyvault.common.io.toIO
import com.mahdiwafy.keyvault.common.model.CheckPasswordSetLeakRequest
import com.mahdiwafy.keyvault.common.model.PasswordPwnage
import com.mahdiwafy.keyvault.common.model.isSkippedPinCode
import com.mahdiwafy.keyvault.common.service.hibp.passwords.PasswordPwnageRepository
import com.mahdiwafy.keyvault.common.usecase.CheckPasswordSetLeak
import com.mahdiwafy.keyvault.common.usecase.GetCheckPinPasswords
import com.mahdiwafy.keyvault.common.usecase.GetCheckPwnedPasswords
import kotlinx.coroutines.flow.first

/**
 * @author Wafy
 */
class CheckPasswordSetLeakImpl(
    private val passwordPwnageRepository: PasswordPwnageRepository,
    private val getCheckPwnedPasswords: GetCheckPwnedPasswords,
    private val getCheckPinPasswords: GetCheckPinPasswords,
) : CheckPasswordSetLeak {
    override fun invoke(
        request: CheckPasswordSetLeakRequest,
    ): IO<Map<String, PasswordPwnage?>> = getCheckPwnedPasswords()
        .toIO()
        .flatMap { canCheckPwnedPassword ->
            if (!canCheckPwnedPassword) {
                val e = PasswordPwnedDisabledException()
                return@flatMap ioRaise(e)
            }

            performCheckPwnedPasswords(
                request = request,
            )
        }

    private fun performCheckPwnedPasswords(
        request: CheckPasswordSetLeakRequest,
    ): IO<Map<String, PasswordPwnage?>> = ioEffect {
        val checkPinPasswords = getCheckPinPasswords()
            .first()
        // PINs the user does not want checked are never sent out.
        val passwords = request.passwords
            .filterNotTo(mutableSetOf()) { it.isSkippedPinCode(checkPinPasswords) }
        passwordPwnageRepository
            .checkMany(
                passwords = passwords,
                cache = request.cache,
            )
            .bind()
    }
}
