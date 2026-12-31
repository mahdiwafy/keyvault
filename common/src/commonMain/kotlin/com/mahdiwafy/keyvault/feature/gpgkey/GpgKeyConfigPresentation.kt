package com.mahdiwafy.keyvault.feature.gpgkey

import com.mahdiwafy.keyvault.common.model.GpgKeyConfig
import com.mahdiwafy.keyvault.feature.localization.TextHolder
import com.mahdiwafy.keyvault.res.Res
import com.mahdiwafy.keyvault.res.generator_gpg_key_modern_text
import com.mahdiwafy.keyvault.res.generator_gpg_key_post_quantum_text
import com.mahdiwafy.keyvault.res.generator_key_rsa_text

val GpgKeyConfig.Type.shortDescription: TextHolder
    get() = when (this) {
        GpgKeyConfig.Type.MODERN -> TextHolder.Res(Res.string.generator_gpg_key_modern_text)
        GpgKeyConfig.Type.RSA -> TextHolder.Res(Res.string.generator_key_rsa_text)
        GpgKeyConfig.Type.ML_DSA_65_ML_KEM_768 ->
            TextHolder.Res(Res.string.generator_gpg_key_post_quantum_text)
    }
