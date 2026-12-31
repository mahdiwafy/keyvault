package com.mahdiwafy.keyvault.autotype

import com.mahdiwafy.keyvault.jna.DesktopLibJna

public fun getSystemAccentColor(): Int = runCatching {
    getSystemAccentColorOrDefault(
        lib = DesktopLibJna.get(),
    )
}.getOrDefault(0)
