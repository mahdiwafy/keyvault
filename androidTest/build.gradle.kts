import com.mahdiwafy.keyvault.buildplugins.android.accountManagementFlavors

plugins {
    id("keyvault.quality")
    id("keyvault.android-library")
}

android {
    namespace = "com.mahdiwafy.keyvault.test"
    testOptions.targetSdk = libs.versions.androidTargetSdk.get().toInt()

    accountManagementFlavors()
}

dependencies {
    implementation(libs.androidx.test.espresso.core)
    implementation(libs.androidx.test.ext.junit)
    implementation(libs.androidx.test.uiautomator)
}
