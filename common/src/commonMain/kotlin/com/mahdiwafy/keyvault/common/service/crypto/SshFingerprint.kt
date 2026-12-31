package com.mahdiwafy.keyvault.common.service.crypto

/**
 * The SSH key fingerprint in the form OpenSSH prints. Older KeyVault items
 * keep the Base64 padding that OpenSSH omits.
 */
fun String.normalizeSshFingerprint(): String =
    if (startsWith("SHA256:")) removeSuffix("=") else this
