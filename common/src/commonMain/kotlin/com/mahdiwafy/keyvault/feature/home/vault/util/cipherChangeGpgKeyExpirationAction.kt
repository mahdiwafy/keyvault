package com.mahdiwafy.keyvault.feature.home.vault.util

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarMonth
import com.mahdiwafy.keyvault.common.io.attempt
import com.mahdiwafy.keyvault.common.io.biFlatTap
import com.mahdiwafy.keyvault.common.io.ioEffect
import com.mahdiwafy.keyvault.common.io.launchIn
import com.mahdiwafy.keyvault.common.model.DSecret
import com.mahdiwafy.keyvault.common.model.ToastMessage
import com.mahdiwafy.keyvault.common.service.crypto.GpgPublicKeyParser
import com.mahdiwafy.keyvault.common.service.crypto.parsePrimaryKeyInfo
import com.mahdiwafy.keyvault.common.service.gpgagent.getGpgAgentFingerprint
import com.mahdiwafy.keyvault.common.service.gpgagent.getGpgAgentPublicKeyArmored
import com.mahdiwafy.keyvault.common.usecase.ChangeGpgKeyExpirationById
import com.mahdiwafy.keyvault.common.usecase.ChangeGpgKeyExpirationByIdRequest
import com.mahdiwafy.keyvault.common.usecase.ChangeGpgKeyExpirationByIdResult
import com.mahdiwafy.keyvault.feature.gpgkey.expiration.createLocalizedGpgKeyExpirationFailureToast
import com.mahdiwafy.keyvault.feature.gpgkey.expiration.requestGpgKeyExpirationChange
import com.mahdiwafy.keyvault.feature.localization.wrap
import com.mahdiwafy.keyvault.feature.navigation.state.RememberStateFlowScope
import com.mahdiwafy.keyvault.feature.navigation.state.translate
import com.mahdiwafy.keyvault.res.Res
import com.mahdiwafy.keyvault.res.*
import com.mahdiwafy.keyvault.ui.FlatItemAction
import com.mahdiwafy.keyvault.ui.icons.icon
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

fun RememberStateFlowScope.cipherChangeGpgKeyExpiryAction(
    gpgPublicKeyParser: GpgPublicKeyParser,
    changeGpgKeyExpirationById: ChangeGpgKeyExpirationById,
    cipher: DSecret,
    before: (() -> Unit)? = null,
    after: ((Boolean) -> Unit)? = null,
) = FlatItemAction(
    id = "cipher.changeGpgKeyExpiry",
    leading = icon(Icons.Outlined.CalendarMonth),
    title = Res.string.ciphers_action_change_gpg_key_expiry_title.wrap(),
    onClick = {
        before?.invoke()
        action {
            val publicKeyArmored = cipher.getGpgAgentPublicKeyArmored()
                ?.takeIf { it.isNotBlank() }
            if (publicKeyArmored == null) {
                message(createLocalizedGpgKeyExpirationFailureToast())
                after?.invoke(false)
                return@action
            }
            val keyFingerprint = cipher.getGpgAgentFingerprint()
            val keyInfo = withContext(Dispatchers.Default) {
                gpgPublicKeyParser.parsePrimaryKeyInfo(
                    armored = publicKeyArmored,
                    fingerprint = keyFingerprint,
                )
            }
            if (keyInfo == null) {
                message(createLocalizedGpgKeyExpirationFailureToast())
                after?.invoke(false)
                return@action
            }
            requestGpgKeyExpirationChange(
                keyInfo = keyInfo,
            ) { change ->
                changeGpgKeyExpirationById(
                    ChangeGpgKeyExpirationByIdRequest(
                        cipherId = cipher.id,
                        expectedPublicKeyArmored = publicKeyArmored,
                        expectedKeyFingerprint = keyFingerprint,
                        change = change,
                    ),
                )
                    .biFlatTap(
                        ifException = { e ->
                            ioEffect {
                                message(e)
                                after?.invoke(false)
                            }
                        },
                        ifSuccess = { result ->
                            ioEffect {
                                when (result) {
                                    ChangeGpgKeyExpirationByIdResult.Success -> {
                                        message(
                                            ToastMessage(
                                                type = ToastMessage.Type.SUCCESS,
                                                title = translate(Res.string.gpg_key_expiry_success_title),
                                                text = translate(Res.string.gpg_key_expiry_cipher_success_message),
                                            ),
                                        )
                                        after?.invoke(true)
                                    }

                                    is ChangeGpgKeyExpirationByIdResult.NotChanged -> {
                                        message(createLocalizedGpgKeyExpirationFailureToast())
                                        after?.invoke(false)
                                    }

                                    is ChangeGpgKeyExpirationByIdResult.CryptoFailure -> {
                                        message(
                                            createLocalizedGpgKeyExpirationFailureToast(result.reason),
                                        )
                                        after?.invoke(false)
                                    }
                                }
                            }
                        },
                    )
                    .attempt()
                    .launchIn(appScope)
            }
        }
    },
)
