package com.mahdiwafy.keyvault.provider.bitwarden.usecase

import com.mahdiwafy.keyvault.common.exception.watchtower.PasswordPwnedDisabledException
import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.io.flatMap
import com.mahdiwafy.keyvault.common.io.ioRaise
import com.mahdiwafy.keyvault.common.io.map
import com.mahdiwafy.keyvault.common.io.toIO
import com.mahdiwafy.keyvault.common.model.CheckPasswordLeakRequest
import com.mahdiwafy.keyvault.common.service.hibp.passwords.PasswordPwnageRepository
import com.mahdiwafy.keyvault.common.usecase.CheckPasswordLeak
import com.mahdiwafy.keyvault.common.usecase.GetCheckPwnedPasswords

/**
 * @author Wafy
 */
class CheckPasswordLeakImpl(
    private val passwordPwnageRepository: PasswordPwnageRepository,
    private val getCheckPwnedPasswords: GetCheckPwnedPasswords,
) : CheckPasswordLeak {
    override fun invoke(
        request: CheckPasswordLeakRequest,
    ): IO<Int> = getCheckPwnedPasswords()
        .toIO()
        .flatMap { canCheckPwnedPassword ->
            if (!canCheckPwnedPassword) {
                val e = PasswordPwnedDisabledException()
                return@flatMap ioRaise(e)
            }

            performCheckPwnedPassword(
                request = request,
            )
        }

    private fun performCheckPwnedPassword(
        request: CheckPasswordLeakRequest,
    ) = passwordPwnageRepository
        .checkOne(
            password = request.password,
            cache = request.cache,
        )
        .map {
            it.occurrences
        }

}
