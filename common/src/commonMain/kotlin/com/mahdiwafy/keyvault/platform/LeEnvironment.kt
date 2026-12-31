package com.mahdiwafy.keyvault.platform

expect object LeEnvironment {
    fun getenv(name: String): String?
}
