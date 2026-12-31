package com.mahdiwafy.keyvault.buildplugins.android

import com.android.build.api.dsl.ApplicationExtension
import com.android.build.api.dsl.CommonExtension
import com.android.build.api.dsl.SigningConfig
import com.mahdiwafy.keyvault.buildplugins.library
import com.mahdiwafy.keyvault.buildplugins.libs
import com.mahdiwafy.keyvault.buildplugins.version
import com.mahdiwafy.keyvault.buildplugins.version.keyvaultVersionInfo
import org.gradle.api.Project
import java.io.File
import java.util.Properties

/** Shared production defaults for the phone and Wear vault applications. */
fun ApplicationExtension.configureKeyVaultApplication(project: Project) {
    ndkVersion = project.libs.version("androidNdk")
    // Both apps ship under the same package, so a Wear install pairs with the phone app.
    namespace = "com.mahdiwafy.keyvault"
    val versionInfo = project.keyvaultVersionInfo()
    defaultConfig {
        applicationId = "com.mahdiwafy.keyvault"
        versionCode = versionInfo.logicalVersion
        versionName = versionInfo.marketingVersion
        // Clear the app's state between orchestrated test invocations.
        testInstrumentationRunnerArguments["clearPackageData"] = "true"
        vectorDrawables.useSupportLibrary = true
    }
    enableCoreLibraryDesugaring(project)
    testOptions.execution = "ANDROIDX_TEST_ORCHESTRATOR"
    project.dependencies.add(
        "androidTestUtil",
        project.libs.library("androidx-test-orchestrator"),
    )
    bundle.language.enableSplit = false
    buildFeatures.buildConfig = true

    signingConfigs.maybeCreate("debug").loadKeyVaultSigning(project, "keyvault-qa")
    signingConfigs.maybeCreate("release").loadKeyVaultSigning(project, "keyvault-release")
    buildTypes.getByName("debug").applicationIdSuffix = ".debug"
    buildTypes.getByName("release").apply {
        signingConfig = signingConfigs.getByName("release")
        isMinifyEnabled = true
        isShrinkResources = true
        proguardFiles(
            getDefaultProguardFile("proguard-android-optimize.txt"),
            project.file("../common/proguard-rules.pro"),
            project.file("proguard-rules.pro"),
        )
    }
    accountManagementFlavors(withAnalytics = true)
}

/** Opt in without adding production signing, flavors or instrumentation policy. */
fun CommonExtension.enableCoreLibraryDesugaring(project: Project) {
    compileOptions.isCoreLibraryDesugaringEnabled = true
    project.dependencies.add(
        "coreLibraryDesugaring",
        project.libs.library("android-desugarjdklibs"),
    )
}

fun CommonExtension.accountManagementFlavors(withAnalytics: Boolean = false) {
    val accountManagementDimension = "accountManagement"
    flavorDimensions += accountManagementDimension
    listOf("playStore" to true, "none" to false).forEach { (name, analytics) ->
        productFlavors.maybeCreate(name).apply {
            dimension = accountManagementDimension
            if (withAnalytics) {
                buildConfigField("boolean", "ANALYTICS", analytics.toString())
            }
        }
    }
}

private fun SigningConfig.loadKeyVaultSigning(project: Project, filePrefix: String) {
    val properties = loadSigningProperties(project.file("$filePrefix.properties"))
    keyAlias = properties.getProperty("key_alias")
    // Keep the existing property names: these map to key/store in this order.
    keyPassword = properties.getProperty("password_store")
    storePassword = properties.getProperty("password_key")
    storeFile = project.file("$filePrefix.keystore")
}

private fun loadSigningProperties(file: File): Properties = Properties().apply {
    if (file.isFile) {
        file.inputStream().use(::load)
    }
}
