package com.mahdiwafy.keyvault.android.autofill

import com.mahdiwafy.keyvault.common.io.bind
import com.mahdiwafy.keyvault.common.service.keyvalue.impl.JsonKeyValueStore
import com.mahdiwafy.keyvault.common.service.settings.impl.SettingsRepositoryImpl
import com.mahdiwafy.keyvault.common.service.text.impl.Base64ServiceImpl
import com.mahdiwafy.keyvault.platform.Platform
import com.mahdiwafy.keyvault.platform.util.defaultAutofillLockedSuggestions
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class AutofillLockedSuggestionsTest {
    @Test
    fun `locked suggestions default on for Android phones and preserve a local opt out`() = runTest {
        val store = JsonKeyValueStore()
        fun settings() = SettingsRepositoryImpl(store, Json, Base64ServiceImpl())

        val initial = settings()
        assertTrue(initial.getAutofillLockedSuggestions().first())
        initial.setAutofillLockedSuggestions(false).bind()

        val reopened = settings()
        assertFalse(reopened.getAutofillLockedSuggestions().first())
        reopened.restore(mapOf("autofill.locked_suggestions" to true)).bind()
        assertFalse(reopened.getAutofillLockedSuggestions().first())
        assertFalse("autofill.locked_suggestions" in reopened.backup().bind())
    }

    @Test
    fun `Wear OS and Chromebooks are excluded from the Android default`() {
        val phone = Platform.Mobile.Android(isChromebook = false, isWatch = false, sdk = 35)
        assertTrue(phone.defaultAutofillLockedSuggestions())
        assertFalse(phone.copy(isWatch = true).defaultAutofillLockedSuggestions())
        assertFalse(phone.copy(isChromebook = true).defaultAutofillLockedSuggestions())
        assertFalse(Platform.Mobile.Ios.Native.defaultAutofillLockedSuggestions())
        assertFalse(Platform.Desktop.Windows.defaultAutofillLockedSuggestions())
    }
}
