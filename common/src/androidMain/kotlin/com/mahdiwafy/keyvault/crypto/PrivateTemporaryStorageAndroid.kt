package com.mahdiwafy.keyvault.crypto

import com.mahdiwafy.keyvault.android.BaseApp
import com.mahdiwafy.keyvault.platform.LocalPath
import com.mahdiwafy.keyvault.util.io.toLocalPath

internal actual fun privateTemporaryStorageDirectory(): LocalPath {
    val context = checkNotNull(BaseApp.context) {
        "Android application context is unavailable for private temporary storage"
    }
    return context.cacheDir.toLocalPath()
}
