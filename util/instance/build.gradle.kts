import com.mahdiwafy.keyvault.buildplugins.cargo.CargoBuildTask
import com.mahdiwafy.keyvault.buildplugins.cargo.NativeLibraryPathArgumentProvider
import com.mahdiwafy.keyvault.buildplugins.cargo.binaryName
import com.mahdiwafy.keyvault.buildplugins.cargo.detectHostPlatform

plugins {
    id("keyvault.quality")
    id("keyvault.kotlin-multiplatform")
    id("keyvault.rust-desktop-library")
}

kotlin {
    jvm("desktop")
    macosArm64()
    sourceSets.getByName("desktopMain").dependencies {
        implementation(project(":util:ffi"))
    }
    sourceSets.getByName("macosArm64Main").dependencies {
        implementation(project(":util:ffi"))
    }
}

val hostPlatform = detectHostPlatform()
val nativeFixture = tasks.register<CargoBuildTask>("cargoBuildNativeInstanceFixture") {
    dependsOn("verifyNativeInstanceDesktopRustTarget")
    // Share compatible Cargo artifacts, serializing writers when both tasks are requested.
    mustRunAfter("cargoBuildNativeInstanceDesktop")
    sourceDir.set(layout.projectDirectory.dir("rust"))
    cargoTargetDir.set(layout.buildDirectory.dir("cargo-target"))
    rustTarget.set(hostPlatform.rustTarget)
    cargoPackage.set("keyvault-instance-core")
    cargoArguments.addAll("--locked", "--bin", "instance-fixture")
    outputBinary.set(
        layout.buildDirectory.file(
            "cargo-target/${hostPlatform.rustTarget}/release/" +
                hostPlatform.binaryName("instance-fixture"),
        ),
    )
}
tasks.named { it == "compileNativeInstanceDesktop" }.configureEach {
    // Package the JNI library after all scheduled writers to the shared Cargo directory finish.
    mustRunAfter(nativeFixture)
}
tasks.withType<Test>().configureEach {
    jvmArgumentProviders.add(
        NativeLibraryPathArgumentProvider(
            "keyvault.nativeInstance.fixturePath",
            files(nativeFixture.flatMap { it.outputBinary }),
        ),
    )
}
