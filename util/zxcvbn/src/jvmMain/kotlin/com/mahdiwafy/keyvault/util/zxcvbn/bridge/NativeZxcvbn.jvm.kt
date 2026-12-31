package com.mahdiwafy.keyvault.util.zxcvbn.bridge

import com.mahdiwafy.keyvault.util.ffi.JniLibrary
import com.mahdiwafy.keyvault.util.zxcvbn.NativeZxcvbnJni
import com.mahdiwafy.keyvault.util.zxcvbn.ZxcvbnException

internal actual object NativeZxcvbn {
    private val library = JniLibrary(
        name = "keyvault_zxcvbn_jni",
        pathProperty = "keyvault.nativeZxcvbn.libraryPath",
        unavailable = ::nativeZxcvbnUnavailable,
        verify = {
            val actual = NativeZxcvbnJni.abiVersion()
            if (actual != NATIVE_ZXCVBN_ABI_VERSION) {
                throw ZxcvbnException(
                    "Unsupported native zxcvbn ABI $actual; expected $NATIVE_ZXCVBN_ABI_VERSION",
                )
            }
        },
    )

    actual fun estimate(
        password: String,
        userInputs: List<String>,
        out: LongArray,
    ): Long = withLibrary {
        NativeZxcvbnJni.estimate(
            password,
            // The hot path passes no user inputs; a null array spares the JNI
            // side an empty-array walk and matches the ABI's "null == empty".
            userInputs.takeIf(List<String>::isNotEmpty)?.toTypedArray(),
            out,
        )
    }

    private inline fun <T> withLibrary(block: () -> T): T {
        return try {
            library.ensureLoaded()
            block()
        } catch (error: UnsatisfiedLinkError) {
            throw nativeZxcvbnUnavailable(error)
        } catch (error: SecurityException) {
            throw nativeZxcvbnUnavailable(error)
        }
    }

    private fun nativeZxcvbnUnavailable(cause: Throwable?): ZxcvbnException =
        ZxcvbnException(
            message = "Native zxcvbn library is unavailable",
            cause = cause,
        )
}
