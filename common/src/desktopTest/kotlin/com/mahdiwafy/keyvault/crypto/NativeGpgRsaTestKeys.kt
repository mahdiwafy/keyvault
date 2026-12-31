package com.mahdiwafy.keyvault.crypto

import com.mahdiwafy.keyvault.common.model.GeneratedGpgKey
import com.mahdiwafy.keyvault.common.model.GpgKeyConfig
import com.mahdiwafy.keyvault.common.model.GpgKeyVersion

/**
 * RSA keys from the native generator, made once for all the tests: each one takes about a second.
 */
internal object NativeGpgRsaTestKeys {
    val v4Config = GpgKeyConfig.Rsa(
        userId = "KeyVault Test <rsa-gpg@test.invalid>",
        length = GpgKeyConfig.RsaLength.B3072,
        version = GpgKeyVersion.V4,
    )
    val v6Config = v4Config.copy(version = GpgKeyVersion.V6)

    val v4: GeneratedGpgKey by lazy { NativeGpgKeyGenerator.generate(v4Config) }
    val v6: GeneratedGpgKey by lazy { NativeGpgKeyGenerator.generate(v6Config) }
}
