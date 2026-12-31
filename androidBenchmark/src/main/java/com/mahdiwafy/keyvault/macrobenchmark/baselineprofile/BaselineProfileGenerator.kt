package com.mahdiwafy.keyvault.macrobenchmark.baselineprofile

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.benchmark.macro.MacrobenchmarkScope
import androidx.benchmark.macro.junit4.BaselineProfileRule
import com.mahdiwafy.keyvault.macrobenchmark.PACKAGE_NAME
import com.mahdiwafy.keyvault.macrobenchmark.enableBenchmarkScreenRecording
import com.mahdiwafy.keyvault.test.feature.coreFeature
import com.mahdiwafy.keyvault.test.feature.ensureGeneratorScreen
import com.mahdiwafy.keyvault.test.feature.ensureMainScreen
import com.mahdiwafy.keyvault.test.feature.ensureSettingsScreen
import com.mahdiwafy.keyvault.test.feature.ensureWatchtowerScreen
import com.mahdiwafy.keyvault.test.feature.generatorFeature
import com.mahdiwafy.keyvault.test.feature.sendsFeature
import com.mahdiwafy.keyvault.test.feature.settingsFeature
import com.mahdiwafy.keyvault.test.feature.trySendsScreen
import com.mahdiwafy.keyvault.test.feature.watchtowerFeature
import com.mahdiwafy.keyvault.test.util.ScreenRecorderTestWatcher
import org.junit.Rule
import org.junit.Test

/**
 * Generates a baseline profile which
 * can be copied to `app/src/main/baseline-prof.txt`.
 */
@RequiresApi(Build.VERSION_CODES.P)
class BaselineProfileGenerator {
    @get:Rule
    val screenRecorder = ScreenRecorderTestWatcher()

    @get:Rule
    val baselineProfileRule = BaselineProfileRule()

    @Test
    fun generateBaselineProfile() {
        enableBenchmarkScreenRecording()
        baselineProfileRule.collect(
            packageName = PACKAGE_NAME,
        ) {
            // This block defines the app's critical user journey. Here we are interested in
            // optimizing for app startup. But you can also navigate and scroll
            // through your most important UI.

            pressHome()
            startApp(PACKAGE_NAME)

            coreFeature.ensureMainScreen()

            walkThroughSends()
            walkThroughGenerator()
            walkThroughWatchtower()
            walkThroughSettings()
        }
    }

    private fun MacrobenchmarkScope.walkThroughSends() {
        sendsFeature.trySendsScreen()
    }

    private fun MacrobenchmarkScope.walkThroughGenerator() {
        generatorFeature.ensureGeneratorScreen()
    }

    private fun MacrobenchmarkScope.walkThroughWatchtower() {
        watchtowerFeature.ensureWatchtowerScreen()
    }

    private fun MacrobenchmarkScope.walkThroughSettings() {
        settingsFeature.ensureSettingsScreen()
    }

    @Test
    fun generateStartupProfile() {
        enableBenchmarkScreenRecording()
        baselineProfileRule.collect(
            packageName = PACKAGE_NAME,
            includeInStartupProfile = true,
        ) {
            pressHome()
            startApp(PACKAGE_NAME)

            coreFeature.ensureMainScreen()
        }
    }
}
