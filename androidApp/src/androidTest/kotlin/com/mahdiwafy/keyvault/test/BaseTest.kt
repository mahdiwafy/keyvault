package com.mahdiwafy.keyvault.keyvault.test

import com.mahdiwafy.keyvault.test.util.ScreenRecorderTestWatcher
import org.junit.Rule

abstract class BaseTest {
    @get:Rule
    val screenRecorder = ScreenRecorderTestWatcher()
}
