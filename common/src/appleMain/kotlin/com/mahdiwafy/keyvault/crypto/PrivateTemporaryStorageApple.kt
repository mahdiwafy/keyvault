package com.mahdiwafy.keyvault.crypto

import com.mahdiwafy.keyvault.platform.LocalPath
import platform.Foundation.NSTemporaryDirectory

internal actual fun privateTemporaryStorageDirectory(): LocalPath =
    LocalPath(NSTemporaryDirectory())
