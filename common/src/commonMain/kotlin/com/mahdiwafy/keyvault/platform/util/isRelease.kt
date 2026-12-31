package com.mahdiwafy.keyvault.platform.util

import com.mahdiwafy.keyvault.build.BuildKonfig

val isRelease: Boolean = BuildKonfig.buildType.lowercase() == "release"
