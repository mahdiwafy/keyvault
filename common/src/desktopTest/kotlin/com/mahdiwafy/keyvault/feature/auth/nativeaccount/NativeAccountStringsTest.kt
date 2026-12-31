package com.mahdiwafy.keyvault.feature.auth.nativeaccount

import com.mahdiwafy.keyvault.common.exception.NativeFileTooLargeException
import com.mahdiwafy.keyvault.common.exception.NativeItemConflictException
import com.mahdiwafy.keyvault.feature.filepicker.humanReadableByteCountSI
import com.mahdiwafy.keyvault.feature.loading.getErrorReadableMessage
import com.mahdiwafy.keyvault.feature.localization.resolveText
import com.mahdiwafy.keyvault.feature.navigation.state.TranslatorScope
import com.mahdiwafy.keyvault.platform.LeContext
import com.mahdiwafy.keyvault.provider.nativeaccount.blob.NATIVE_FILE_MAX_BYTES
import com.mahdiwafy.keyvault.res.Res
import com.mahdiwafy.keyvault.res.changepassword_native_accounts_need_attention_plural
import com.mahdiwafy.keyvault.res.error_file_must_be_n_or_smaller
import com.mahdiwafy.keyvault.res.native_conflicts_title
import com.mahdiwafy.keyvault.res.native_key_protection_title
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals

class NativeAccountStringsTest {
    private val translator = TranslatorScope.of(LeContext())

    @Test
    fun streamingLimitMatchesThePicker() = runTest {
        val limit = humanReadableByteCountSI(NATIVE_FILE_MAX_BYTES)
        val picker = translator.translate(Res.string.error_file_must_be_n_or_smaller, limit)
        val error = NativeFileTooLargeException()
        assertEquals(picker, getErrorReadableMessage(error, translator).title)
        assertEquals(picker, error.title.resolveText())
    }

    @Test
    fun conflictMessageUsesTheTranslatedAction() = runTest {
        val error = NativeItemConflictException()
        val title = getErrorReadableMessage(error, translator).title
        assertContains(title, translator.translate(Res.string.native_conflicts_title))
        assertEquals(title, error.title.resolveText())
    }

    @Test
    fun passwordWarningIncludesTheCountAndSectionTitle() = runTest {
        val section = translator.translate(Res.string.native_key_protection_title)
        for (count in listOf(1, 2, 21)) {
            val message = translator.translate(
                Res.plurals.changepassword_native_accounts_need_attention_plural,
                count,
                count,
                section,
            )
            assertContains(message, count.toString())
            assertContains(message, section)
        }
    }
}
