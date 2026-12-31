package com.mahdiwafy.keyvault.keyvault.test.core

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.filters.LargeTest
import androidx.test.uiautomator.uiAutomator
import com.mahdiwafy.keyvault.keyvault.test.BaseTest
import com.mahdiwafy.keyvault.keyvault.test.PACKAGE_NAME
import com.mahdiwafy.keyvault.test.feature.coreFeature
import com.mahdiwafy.keyvault.test.feature.ensureMainScreen
import com.mahdiwafy.keyvault.test.feature.launchDefaultActivityAndWait
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
@LargeTest
class CreateVaultTest : BaseTest() {
    @Test
    @Throws(Exception::class)
    fun createVaultTest() = uiAutomator {
        coreFeature.launchDefaultActivityAndWait(PACKAGE_NAME)
        coreFeature.ensureMainScreen()
    }
}
