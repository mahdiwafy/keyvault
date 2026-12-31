plugins {
    id("keyvault.android-application")
}

android {
    namespace = "com.mahdiwafy.keyvault.autofillcontrol"

    defaultConfig {
        applicationId = "com.mahdiwafy.keyvault.autofillcontrol"
        // Presentations and Field, the current dataset API, start at 33.
        minSdk = 33
        versionCode = 1
        versionName = "1"
    }
}

dependencies {
    implementation(libs.androidx.autofill)
}
