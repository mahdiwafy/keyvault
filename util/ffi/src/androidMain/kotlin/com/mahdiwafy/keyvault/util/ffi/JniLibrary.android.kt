package com.mahdiwafy.keyvault.util.ffi

internal actual fun loadBundledJniLibrary(name: String): Boolean {
    System.loadLibrary(name)
    return true
}
