package com.mahdiwafy.keyvault.provider.nativeaccount.store

// Kotlin/Native has no managed heap ceiling comparable to the JVM's.
internal actual fun nativeHeapHeadroom(): Long? = null
