package com.mahdiwafy.keyvault.util.ffi

import kotlin.test.Test
import kotlin.test.assertFailsWith
import kotlin.test.assertIs

class JniLibraryAndroidTest {
    @Test
    fun missingSystemLibraryIsUnavailable() {
        val library = JniLibrary(
            name = "keyvault_ffi_test_jni",
            pathProperty = "keyvault.nativeFfiTest.libraryPath",
            unavailable = { cause -> IllegalStateException("unavailable", cause) },
        )

        val error = assertFailsWith<IllegalStateException> { library.ensureLoaded() }
        assertIs<UnsatisfiedLinkError>(error.cause)
    }
}
