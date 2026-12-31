package com.mahdiwafy.keyvault.crypto

internal class GpgUnsupportedKeyVersionException(
    val version: Int,
) : IllegalArgumentException("OpenPGP V2/V3 keys are not supported.")
