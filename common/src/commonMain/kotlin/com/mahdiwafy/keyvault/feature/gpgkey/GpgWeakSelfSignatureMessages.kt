package com.mahdiwafy.keyvault.feature.gpgkey

import com.mahdiwafy.keyvault.feature.navigation.state.TranslatorScope
import com.mahdiwafy.keyvault.res.Res
import com.mahdiwafy.keyvault.res.gpg_key_expiry_subkey_weak_self_signature_algorithms
import com.mahdiwafy.keyvault.res.gpg_key_expiry_subkey_weak_self_signature_generic
import com.mahdiwafy.keyvault.res.gpg_key_status_weak_self_signature_algorithms_text
import com.mahdiwafy.keyvault.res.gpg_key_status_weak_self_signature_generic_text
import org.jetbrains.compose.resources.StringResource

internal suspend fun TranslatorScope.translateGpgWeakSelfSignature(
    algorithms: List<String>,
): String = translateGpgWeakSelfSignature(
    algorithms = algorithms,
    generic = Res.string.gpg_key_status_weak_self_signature_generic_text,
    detailed = Res.string.gpg_key_status_weak_self_signature_algorithms_text,
)

internal suspend fun TranslatorScope.translateGpgSubKeyWeakSelfSignature(
    algorithms: List<String>,
): String = translateGpgWeakSelfSignature(
    algorithms = algorithms,
    generic = Res.string.gpg_key_expiry_subkey_weak_self_signature_generic,
    detailed = Res.string.gpg_key_expiry_subkey_weak_self_signature_algorithms,
)

private suspend fun TranslatorScope.translateGpgWeakSelfSignature(
    algorithms: List<String>,
    generic: StringResource,
    detailed: StringResource,
): String {
    val names = algorithms.filter { it.isNotBlank() }.distinct().joinToString()
    return if (names.isEmpty()) {
        translate(generic)
    } else {
        translate(detailed, names)
    }
}
