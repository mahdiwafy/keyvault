package com.mahdiwafy.keyvault.keyvault.test

import com.mahdiwafy.keyvault.BuildConfig

/**
 * Convenience parameter to use proper package name
 * with regards to build type and build flavor.
 */
val PACKAGE_NAME = StringBuilder("com.mahdiwafy.keyvault").apply {
    val hasSuffix = when (BuildConfig.BUILD_TYPE) {
        "debug" -> true
        else -> false
    }
    if (hasSuffix) {
        append(".${BuildConfig.BUILD_TYPE}")
    }
}.toString()
