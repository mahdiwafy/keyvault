package com.mahdiwafy.keyvault.provider.nativeaccount.store

internal actual fun nativeHeapHeadroom(): Long? {
    val runtime = Runtime.getRuntime()
    val used = runtime.totalMemory() - runtime.freeMemory()
    return (runtime.maxMemory() - used).coerceAtLeast(0L)
}
