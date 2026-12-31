package com.mahdiwafy.keyvault.feature.biometric

import com.mahdiwafy.keyvault.autotype.biometricsPrepareEnrollment
import com.mahdiwafy.keyvault.autotype.biometricsUnwrapSecret
import com.mahdiwafy.keyvault.autotype.biometricsVerify
import com.mahdiwafy.keyvault.autotype.biometricsWrapSecret
import com.mahdiwafy.keyvault.common.io.bindBlocking
import com.mahdiwafy.keyvault.common.io.ioEffect
import com.mahdiwafy.keyvault.common.model.BiometricPurpose
import com.mahdiwafy.keyvault.common.util.useAndClear
import com.mahdiwafy.keyvault.platform.LeBiometricCipher
import com.mahdiwafy.keyvault.platform.LeBiometricCipherLinux
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive

class BiometricPromptHostLinux internal constructor(
    private val operations: LinuxBiometricOperations,
) : BiometricPromptHost {
    constructor() : this(NativeLinuxBiometricOperations)

    override suspend fun createCipher(purpose: BiometricPurpose): LeBiometricCipher =
        when (purpose) {
            is BiometricPurpose.Encrypt -> LeBiometricCipherLinux.forEncryption { secret ->
                ioEffect { operations.protect(secret) }.bindBlocking()
            }
            is BiometricPurpose.Decrypt -> LeBiometricCipherLinux.forDecryption(purpose.iv.byteArray)
        }

    override suspend fun materialize(request: BiometricPromptRequest, cipher: LeBiometricCipher) {
        val linuxCipher = cipher as? LeBiometricCipherLinux
            ?: error("Unsupported desktop biometric cipher.")
        // The cipher instance is shared by every prompt of this unlock screen,
        // so do not clear it here: a plaintext a previous prompt released may
        // still be waiting for its unlock job. A completed decryption replaces
        // it and a failed prompt clears it.
        if (linuxCipher.forEncryption) {
            // Explicit enrollment installs the polkit policy, which may ask
            // for administrator approval, and then requires confirmation.
            // Password rearming calls encode directly and must not prompt.
            operations.prepareEnrollment()
            operations.verify(request)
        } else {
            operations.release(request, linuxCipher.iv).useAndClear { secret ->
                currentCoroutineContext().ensureActive()
                linuxCipher.completeDecryption(secret)
            }
        }
    }
}

internal interface LinuxBiometricOperations {
    suspend fun prepareEnrollment()
    suspend fun verify(request: BiometricPromptRequest)
    suspend fun protect(secret: ByteArray): ByteArray
    suspend fun release(request: BiometricPromptRequest, handle: ByteArray): ByteArray
}

private object NativeLinuxBiometricOperations : LinuxBiometricOperations {
    override suspend fun prepareEnrollment() = biometricsPrepareEnrollment()

    override suspend fun verify(request: BiometricPromptRequest) = biometricsVerify(
        windowHandle = request.windowHandle,
        title = request.title,
    )

    override suspend fun protect(secret: ByteArray): ByteArray = biometricsWrapSecret(
        windowHandle = 0L,
        title = "",
        secret = secret,
    )

    override suspend fun release(request: BiometricPromptRequest, handle: ByteArray): ByteArray =
        biometricsUnwrapSecret(
            windowHandle = request.windowHandle,
            title = request.title,
            wrappedSecret = handle,
        )
}
