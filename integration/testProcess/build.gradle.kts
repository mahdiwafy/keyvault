plugins {
    id("keyvault.quality")
    id("org.jetbrains.kotlin.jvm")
}

kotlin {
    jvmToolchain(libs.versions.jdk.get().toInt())
}
