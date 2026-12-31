plugins {
    id("keyvault.android-application")
    alias(libs.plugins.compose)
    alias(libs.plugins.kotlin.plugin.compose)
    id("keyvault.detekt-custom-rules")
}

detektCustomRules {
    androidVariant("debug")
}

android {
    namespace = "com.mahdiwafy.keyvault.ipctestclient"

    defaultConfig {
        applicationId = "com.mahdiwafy.keyvault.ipctestclient"
        versionCode = 1
        versionName = "1"
    }
}

dependencies {
    implementation(libs.openkeychain.openpgp.api)
    implementation(libs.openkeychain.sshauthentication.api)

    implementation(libs.androidx.activity.compose)
    implementation(libs.jetbrains.compose.runtime)
    implementation(libs.jetbrains.compose.foundation)
    implementation(libs.jetbrains.compose.material3)
    implementation(libs.jetbrains.compose.ui.tooling.preview)
    implementation(libs.kotlinx.coroutines.android)

    debugImplementation(libs.jetbrains.compose.ui.tooling)

    androidTestImplementation(libs.androidx.test.core)
    androidTestImplementation(libs.androidx.test.ext.junit)
    androidTestImplementation(libs.androidx.test.runner)
    androidTestImplementation(libs.androidx.test.rules)
    androidTestImplementation(libs.androidx.test.uiautomator)
    androidTestImplementation(libs.bouncycastle.bcpg)
}
