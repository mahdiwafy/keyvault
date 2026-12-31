package com.mahdiwafy.keyvault.platform

actual val isPortable: Boolean = CurrentPlatform == Platform.Desktop.Windows &&
    System.getProperty("keyvault.distribution") == "portable"
