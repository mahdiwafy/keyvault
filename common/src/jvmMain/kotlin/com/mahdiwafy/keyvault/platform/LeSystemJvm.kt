package com.mahdiwafy.keyvault.platform

actual object LeSystem {
    actual val lineSeparator: String
        get() = System.lineSeparator()
}
