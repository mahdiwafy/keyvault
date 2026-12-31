plugins {
    id("keyvault.android-library")
    id("keyvault.detekt-custom-rules")
}

detektCustomRules {
    androidVariant("debug")
}

android {
    namespace = "com.mahdiwafy.keyvault.android.autofill"
}

dependencies {
    testImplementation(kotlin("test"))
    testImplementation(libs.junit)
}
