package com.mahdiwafy.keyvault.util.foundation

expect fun ByteArray.constantTimeEquals(
    other: ByteArray,
): Boolean
