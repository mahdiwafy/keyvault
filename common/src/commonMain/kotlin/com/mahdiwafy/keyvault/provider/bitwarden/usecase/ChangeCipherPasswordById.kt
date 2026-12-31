package com.mahdiwafy.keyvault.provider.bitwarden.usecase

import arrow.optics.dsl.notNull
import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.io.attempt
import com.mahdiwafy.keyvault.common.io.bind
import com.mahdiwafy.keyvault.common.io.flatMap
import com.mahdiwafy.keyvault.common.io.ioUnit
import com.mahdiwafy.keyvault.common.io.map
import com.mahdiwafy.keyvault.common.usecase.ChangeCipherPasswordById
import com.mahdiwafy.keyvault.common.usecase.GetPasswordStrength
import com.mahdiwafy.keyvault.core.store.bitwarden.BitwardenCipher
import com.mahdiwafy.keyvault.core.store.bitwarden.login
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.util.ModifyCipherById
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.util.CipherPart
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.util.CipherParts
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.util.withPasswordChange
import kotlin.time.Clock

/**
 * @author Wafy
 */
class ChangeCipherPasswordByIdImpl(
    private val modifyCipherById: ModifyCipherById,
    private val getPasswordStrength: GetPasswordStrength,
) : ChangeCipherPasswordById {
    companion object {
        private const val TAG = "ChangeCipherPasswordById.bitwarden"
    }

    override fun invoke(
        cipherIdsToPasswords: Map<String, String>,
    ): IO<Unit> = withReads(cipherIdsToPasswords, reads = emptyMap())

    // The dialog was opened on the items: it gives the revisions it read.
    override fun withReads(
        cipherIdsToPasswords: Map<String, String>,
        reads: Map<String, Long>,
    ): IO<Unit> = ioUnit()
        .flatMap {
            val now = Clock.System.now()
            modifyCipherById(
                cipherIdsToPasswords
                    .keys,
                // The earlier password is a new element of the history; the
                // strength is worked out, and written by a save of its own.
                parts = CipherParts.Of(
                    CipherPart.LoginPassword,
                    CipherPart.LoginPasswordRevisionDate,
                    CipherPart.PasswordHistory,
                ),
                reads = reads,
            ) { model ->
                val password = cipherIdsToPasswords.getValue(model.cipherId)
                    // so we can clear password
                    .takeUnless { it.isEmpty() }
                val passwordStrength = password
                    ?.let { pwd ->
                        getPasswordStrength(pwd)
                            .map { ps ->
                                BitwardenCipher.Login.PasswordStrength(
                                    password = pwd,
                                    crackTimeSeconds = ps.crackTimeSeconds,
                                    version = ps.version,
                                )
                            }
                    }?.attempt()?.bind()?.getOrNull()

                var new = model
                val oldPasswordHistory = new.data_.passwordHistory
                var passwordHistory = oldPasswordHistory
                val data = BitwardenCipher.login.notNull.modify(new.data_) { login ->
                    passwordHistory = oldPasswordHistory.withPasswordChange(
                        previousPassword = login.password,
                        nextPassword = password,
                        at = now,
                    )

                    val passwordRevisionDate = now
                        .takeIf {
                            // The password must be v2+ to have the revision date.
                            password != login.password &&
                                    (login.passwordRevisionDate != null || login.password != null)
                        }
                        ?: login.passwordRevisionDate

                    login.copy(
                        password = password,
                        passwordRevisionDate = passwordRevisionDate,
                        passwordStrength = passwordStrength,
                    )
                }.copy(passwordHistory = passwordHistory)
                new = new.copy(
                    data_ = data,
                )
                new
            }
        }.map { Unit }
}
