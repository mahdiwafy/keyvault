package com.mahdiwafy.keyvault.buildplugins.cargo

import com.mahdiwafy.keyvault.buildplugins.fixtureGradleRunner
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class CargoOfflineFunctionalTest {
    @get:Rule
    val temporaryFolder = TemporaryFolder()

    @Test
    fun sharedOfflineSettingReachesGenericHelperTasksAndCanBeOverridden() {
        val root = temporaryFolder.newFolder()
        root.resolve("settings.gradle.kts").writeText("rootProject.name = \"native-helper\"")
        root.resolve("build.gradle.kts").writeText(
            """
            import com.mahdiwafy.keyvault.buildplugins.cargo.CargoBuildTask
            plugins { id("keyvault.cargo-common") }
            val inherited = tasks.register<CargoBuildTask>("inherited")
            val overridden = tasks.register<CargoBuildTask>("overridden") { offline.set(false) }
            tasks.register("verifyOffline") {
                doLast {
                    check(inherited.get().offline.get())
                    check(!overridden.get().offline.get())
                }
            }
            """.trimIndent(),
        )
        fixtureGradleRunner(root, "verifyOffline", "-Pkeyvault.nativeCargo.cargoOffline=true").build()
    }
}
