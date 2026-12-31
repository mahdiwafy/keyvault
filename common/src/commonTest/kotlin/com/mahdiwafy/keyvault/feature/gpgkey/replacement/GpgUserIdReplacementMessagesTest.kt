package com.mahdiwafy.keyvault.feature.gpgkey.replacement

import com.mahdiwafy.keyvault.common.service.crypto.GpgUserIdMutationError as ReplacementFailure
import com.mahdiwafy.keyvault.feature.gpgkey.RecordingGpgTranslator
import com.mahdiwafy.keyvault.nativecrypto.OPEN_PGP_MAX_USER_ID_UTF8_BYTES
import com.mahdiwafy.keyvault.res.Res
import com.mahdiwafy.keyvault.res.gpg_user_id_replacement_invalid_message_with_limit
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

class GpgUserIdReplacementMessagesTest {
    @Test
    fun `invalid user id message receives the validator byte limit`() = runTest {
        val translator = RecordingGpgTranslator()
        translator.translateGpgUserIdReplacementMessage(
            gpgUserIdReplacementFailureMessage(ReplacementFailure.InvalidNewUserId),
        )
        val expected = Res.string.gpg_user_id_replacement_invalid_message_with_limit to
            listOf<Any>(OPEN_PGP_MAX_USER_ID_UTF8_BYTES)
        assertEquals(expected, translator.calls.single())
    }
}
